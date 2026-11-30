package fr.univparisnanterre.ongerp.reporting;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReportingService {
    private final JdbcTemplate jdbc;
    private final OrganisationCourante organisation;

    public ReportingService(JdbcTemplate jdbc, OrganisationCourante organisation) {
        this.jdbc = jdbc;
        this.organisation = organisation;
    }

    // Les dons et les depenses sont calcules separement pour ne pas compter deux fois les montants.
    private static final String RAPPORTS = """
            SELECT p.id, p.titre, p.statut, p.budget_previsionnel,
                   COALESCE(dons.total, 0) AS dons, COALESCE(depenses.total, 0) AS depenses,
                   missions.total AS missions, missions.planifiees, missions.a_venir,
                   missions.en_cours, missions.terminees, missions.annulees,
                   affectations.total AS affectations, besoins.restantes
            FROM projet p
            CROSS JOIN LATERAL (
                SELECT SUM(montant) AS total FROM don
                WHERE organisation_id = p.organisation_id AND projet_id = p.id
            ) dons
            CROSS JOIN LATERAL (
                SELECT SUM(montant) AS total FROM depense
                WHERE organisation_id = p.organisation_id AND projet_id = p.id
            ) depenses
            CROSS JOIN LATERAL (
                SELECT COUNT(*) AS total,
                       COUNT(*) FILTER (WHERE statut = 'PLANIFIEE') AS planifiees,
                       COUNT(*) FILTER (WHERE statut = 'PLANIFIEE' AND debut > CURRENT_TIMESTAMP) AS a_venir,
                       COUNT(*) FILTER (WHERE statut = 'EN_COURS') AS en_cours,
                       COUNT(*) FILTER (WHERE statut = 'TERMINEE') AS terminees,
                       COUNT(*) FILTER (WHERE statut = 'ANNULEE') AS annulees
                FROM mission WHERE organisation_id = p.organisation_id AND projet_id = p.id
            ) missions
            CROSS JOIN LATERAL (
                SELECT COUNT(*) AS total FROM affectation a
                JOIN mission m ON m.id = a.mission_id AND m.organisation_id = a.organisation_id
                WHERE m.organisation_id = p.organisation_id AND m.projet_id = p.id
                  AND a.statut = 'CONFIRMEE' AND m.statut <> 'ANNULEE'
            ) affectations
            CROSS JOIN LATERAL (
                SELECT COALESCE(SUM(GREATEST(b.effectif_requis - (
                    SELECT COUNT(*) FROM affectation a
                    WHERE a.organisation_id = b.organisation_id AND a.mission_id = b.mission_id
                      AND LOWER(a.competence_affectee) = LOWER(b.competence) AND a.statut = 'CONFIRMEE'
                ), 0)), 0) AS restantes
                FROM besoin_mission b
                JOIN mission m ON m.id = b.mission_id AND m.organisation_id = b.organisation_id
                WHERE m.organisation_id = p.organisation_id AND m.projet_id = p.id
                  AND m.statut IN ('PLANIFIEE', 'EN_COURS')
            ) besoins
            WHERE p.organisation_id = ?
            """;

    private List<RapportProjetDto> rapports(long orgId, Long projetId) {
        String sql = RAPPORTS + (projetId == null ? "" : " AND p.id = ?") + " ORDER BY p.id";
        Object[] params = projetId == null ? new Object[]{orgId} : new Object[]{orgId, projetId};
        return jdbc.query(sql, (rs, n) -> {
            BigDecimal budget = rs.getBigDecimal("budget_previsionnel");
            BigDecimal dons = rs.getBigDecimal("dons");
            BigDecimal depenses = rs.getBigDecimal("depenses");
            return new RapportProjetDto(rs.getLong("id"), rs.getString("titre"), rs.getString("statut"),
                    budget, dons, depenses, dons.subtract(depenses), budget.subtract(depenses),
                    rs.getLong("missions"), rs.getLong("planifiees"), rs.getLong("a_venir"),
                    rs.getLong("en_cours"), rs.getLong("terminees"), rs.getLong("annulees"),
                    rs.getLong("affectations"), rs.getLong("restantes"));
        }, params);
    }

    public List<RapportProjetDto> rapports() {
        return rapports(organisation.id(), null);
    }

    public RapportProjetDto rapport(long projetId) {
        var resultats = rapports(organisation.id(), projetId);
        if (resultats.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Projet introuvable");
        }
        return resultats.getFirst();
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public TableauBordDto tableauBord() {
        long orgId = organisation.id();
        var projets = rapports(orgId, null);
        long benevoles = jdbc.queryForObject("SELECT COUNT(*) FROM benevole WHERE organisation_id = ?",
                Long.class, orgId);
        long actifs = jdbc.queryForObject("SELECT COUNT(*) FROM benevole WHERE organisation_id = ? AND actif",
                Long.class, orgId);
        long disponibles = jdbc.queryForObject("""
                SELECT COUNT(*) FROM benevole b
                WHERE b.organisation_id = ? AND b.actif
                  AND EXISTS (SELECT 1 FROM disponibilite d
                      WHERE d.organisation_id = b.organisation_id AND d.benevole_id = b.id
                        AND d.debut <= CURRENT_TIMESTAMP AND d.fin > CURRENT_TIMESTAMP)
                  AND NOT EXISTS (SELECT 1 FROM affectation a
                      JOIN mission m ON m.id = a.mission_id AND m.organisation_id = a.organisation_id
                      WHERE a.organisation_id = b.organisation_id AND a.benevole_id = b.id
                        AND a.statut = 'CONFIRMEE' AND m.statut IN ('PLANIFIEE', 'EN_COURS')
                        AND m.debut <= CURRENT_TIMESTAMP AND m.fin > CURRENT_TIMESTAMP)
                """, Long.class, orgId);
        return totaliser(projets, benevoles, actifs, disponibles);
    }

    static TableauBordDto totaliser(List<RapportProjetDto> projets, long benevoles, long actifs, long disponibles) {
        long enCours = 0, missions = 0, planifiees = 0, aVenir = 0, missionsEnCours = 0;
        long terminees = 0, annulees = 0, affectations = 0, places = 0;
        BigDecimal budget = BigDecimal.ZERO, dons = BigDecimal.ZERO, depenses = BigDecimal.ZERO;
        for (RapportProjetDto p : projets) {
            if (p.statut().equals("EN_COURS")) enCours++;
            missions += p.missions();
            planifiees += p.missionsPlanifiees();
            aVenir += p.missionsAVenir();
            missionsEnCours += p.missionsEnCours();
            terminees += p.missionsTerminees();
            annulees += p.missionsAnnulees();
            affectations += p.affectationsConfirmees();
            places += p.placesRestantes();
            budget = budget.add(p.budgetPrevisionnel());
            dons = dons.add(p.totalDons());
            depenses = depenses.add(p.totalDepenses());
        }
        return new TableauBordDto(projets.size(), enCours, benevoles, actifs, disponibles, missions, planifiees,
                aVenir, missionsEnCours, terminees, annulees, affectations, places,
                budget, dons, depenses, dons.subtract(depenses), budget.subtract(depenses));
    }
}
