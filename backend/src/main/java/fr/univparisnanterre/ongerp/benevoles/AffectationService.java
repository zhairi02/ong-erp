package fr.univparisnanterre.ongerp.benevoles;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AffectationService {

    private final JdbcTemplate jdbc;
    private final OrganisationCourante organisation;
    private final BenevoleService benevoles;

    public AffectationService(JdbcTemplate jdbc, OrganisationCourante organisation,
                             BenevoleService benevoles) {
        this.jdbc = jdbc;
        this.organisation = organisation;
        this.benevoles = benevoles;
    }

    public List<AffectationDto> lister(long missionId) {
        trouverMission(missionId);
        return jdbc.query("""
                SELECT a.id, a.mission_id, a.benevole_id, b.nom,
                       a.competence_affectee, a.statut
                FROM affectation a
                JOIN benevole b ON b.id = a.benevole_id AND b.organisation_id = a.organisation_id
                WHERE a.organisation_id = ? AND a.mission_id = ? ORDER BY b.nom
                """, (rs, n) -> new AffectationDto(
                rs.getLong("id"), rs.getLong("mission_id"), rs.getLong("benevole_id"),
                rs.getString("nom"), rs.getString("competence_affectee"), rs.getString("statut")
        ), organisation.id(), missionId);
    }

    @Transactional
    public AffectationDto affecter(long missionId, AffectationForm form) {
        // On verrouille aussi le benevole pour eviter deux affectations simultanees.
        benevoles.verrouiller(organisation.id(), form.benevoleId());
        // On verrouille la mission pendant la verification des places.
        var ids = jdbc.queryForList("SELECT id FROM mission WHERE organisation_id = ? AND id = ? FOR UPDATE",
                Long.class, organisation.id(), missionId);
        if (ids.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Mission introuvable");
        }
        Mission mission = trouverMission(missionId);
        if (mission.statut().equals("ANNULEE") || mission.statut().equals("TERMINEE")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mission deja terminee ou annulee");
        }
        BenevoleDto benevole = benevoles.trouver(form.benevoleId());
        if (!benevole.actif()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Benevole inactif");
        }
        long orgId = organisation.id();
        Integer dispo = jdbc.queryForObject("""
                SELECT COUNT(*) FROM disponibilite
                WHERE organisation_id = ? AND benevole_id = ? AND debut <= ? AND fin >= ?
                """, Integer.class, orgId, benevole.id(), mission.debut(), mission.fin());
        if (dispo == null || dispo == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Benevole non disponible");
        }
        Integer conflit = jdbc.queryForObject("""
                SELECT COUNT(*) FROM affectation a
                JOIN mission m ON m.id = a.mission_id AND m.organisation_id = a.organisation_id
                WHERE a.organisation_id = ? AND a.benevole_id = ? AND a.statut = 'CONFIRMEE'
                AND m.statut <> 'ANNULEE' AND m.debut < ? AND m.fin > ? AND a.mission_id <> ?
                """, Integer.class, orgId, benevole.id(), mission.fin(), mission.debut(), missionId);
        if (conflit != null && conflit > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Deja affecte sur ce creneau");
        }

        String competence = verifierCompetence(orgId, missionId, benevole, form.competence());
        var anciennes = jdbc.queryForList("""
                SELECT statut FROM affectation
                WHERE organisation_id = ? AND mission_id = ? AND benevole_id = ?
                """, String.class, orgId, missionId, benevole.id());
        if (!anciennes.isEmpty() && anciennes.get(0).equals("CONFIRMEE")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Benevole deja affecte");
        }
        if (anciennes.isEmpty()) {
            jdbc.update("""
                    INSERT INTO affectation (organisation_id, mission_id, benevole_id, competence_affectee)
                    VALUES (?, ?, ?, ?)
                    """, orgId, missionId, benevole.id(), competence);
        } else {
            jdbc.update("""
                    UPDATE affectation SET statut = 'CONFIRMEE', competence_affectee = ?
                    WHERE organisation_id = ? AND mission_id = ? AND benevole_id = ?
                    """, competence, orgId, missionId, benevole.id());
        }
        return lister(missionId).stream()
                .filter(a -> a.benevoleId().equals(benevole.id()))
                .findFirst().orElseThrow();
    }

    @Transactional
    public void annuler(long missionId, long benevoleId) {
        trouverMission(missionId);
        int nombre = jdbc.update("""
                UPDATE affectation SET statut = 'ANNULEE'
                WHERE organisation_id = ? AND mission_id = ? AND benevole_id = ?
                """, organisation.id(), missionId, benevoleId);
        if (nombre == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Affectation introuvable");
        }
    }

    private String verifierCompetence(long orgId, long missionId, BenevoleDto benevole,
                                      String competenceDemandee) {
        List<Besoin> besoins = jdbc.query("""
                SELECT competence, effectif_requis FROM besoin_mission
                WHERE organisation_id = ? AND mission_id = ?
                """, (rs, n) -> new Besoin(rs.getString("competence"), rs.getInt("effectif_requis")),
                orgId, missionId);
        if (besoins.isEmpty()) {
            return null;
        }
        if (competenceDemandee == null || competenceDemandee.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preciser la competence pour cette mission");
        }
        String competence = competenceDemandee.trim().toLowerCase(Locale.ROOT);
        Besoin besoinChoisi = null;
        for (Besoin besoin : besoins) {
            if (besoin.competence().equalsIgnoreCase(competence)) {
                besoinChoisi = besoin;
                break;
            }
        }
        if (besoinChoisi == null || !benevole.competences().contains(competence)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Competence manquante ou non demandee");
        }
        Integer places = jdbc.queryForObject("""
                SELECT COUNT(*) FROM affectation
                WHERE organisation_id = ? AND mission_id = ?
                AND statut = 'CONFIRMEE' AND competence_affectee = ?
                """, Integer.class, orgId, missionId, competence);
        if (places != null && places >= besoinChoisi.effectif()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Effectif deja atteint");
        }
        return competence;
    }

    private Mission trouverMission(long missionId) {
        var missions = jdbc.query("""
                SELECT debut, fin, statut FROM mission
                WHERE organisation_id = ? AND id = ?
                """, (rs, n) -> new Mission(
                rs.getObject("debut", OffsetDateTime.class),
                rs.getObject("fin", OffsetDateTime.class), rs.getString("statut")
        ), organisation.id(), missionId);
        if (missions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Mission introuvable");
        }
        return missions.get(0);
    }

    private record Mission(OffsetDateTime debut, OffsetDateTime fin, String statut) {
    }

    private record Besoin(String competence, int effectif) {
    }
}
