package fr.univparisnanterre.ongerp.projets;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProjetService {
    private final JdbcTemplate jdbc;
    private final OrganisationCourante organisation;

    public ProjetService(JdbcTemplate jdbc, OrganisationCourante organisation) {
        this.jdbc = jdbc;
        this.organisation = organisation;
    }

    public List<ProjetDto> lister() {
        return jdbc.query("SELECT * FROM projet WHERE organisation_id = ? ORDER BY id",
                this::versDto, organisation.id());
    }

    public ProjetDto trouver(long id) {
        return trouver(organisation.id(), id);
    }

    ProjetDto trouver(long org, long id) {
        var projets = jdbc.query("SELECT * FROM projet WHERE organisation_id = ? AND id = ?",
                this::versDto, org, id);
        if (projets.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Projet introuvable");
        return projets.getFirst();
    }

    @Transactional
    public ProjetDto ajouter(ProjetForm form) {
        verifier(form);
        long org = organisation.id();
        var statut = form.statut() == null ? StatutProjet.BROUILLON : form.statut();
        long id = jdbc.queryForObject("""
                INSERT INTO projet (organisation_id, titre, description, budget_previsionnel,
                    objectif_familles, date_debut, date_fin, statut)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id
                """, Long.class, org, form.titre().trim(), form.description(), form.budgetPrevisionnel(),
                form.objectifFamilles(), form.dateDebut(), form.dateFin(), statut.name());
        return trouver(org, id);
    }

    @Transactional
    public ProjetDto modifier(long id, ProjetForm form) {
        verifier(form);
        long org = organisation.id();
        var ancien = trouver(org, id);
        var statut = form.statut() == null ? ancien.statut() : form.statut();
        jdbc.update("""
                UPDATE projet SET titre = ?, description = ?, budget_previsionnel = ?,
                    objectif_familles = ?, date_debut = ?, date_fin = ?, statut = ?
                WHERE organisation_id = ? AND id = ?
                """, form.titre().trim(), form.description(), form.budgetPrevisionnel(),
                form.objectifFamilles(), form.dateDebut(), form.dateFin(), statut.name(), org, id);
        return trouver(org, id);
    }

    private void verifier(ProjetForm form) {
        if (form.titre() == null || form.titre().isBlank() || form.budgetPrevisionnel() == null
                || form.budgetPrevisionnel().signum() < 0
                || (form.objectifFamilles() != null && form.objectifFamilles() < 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Titre, budget ou objectif invalide");
        }
        if (form.dateDebut() != null && form.dateFin() != null && form.dateFin().isBefore(form.dateDebut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La date de fin precede le debut");
        }
    }

    private ProjetDto versDto(ResultSet rs, int n) throws SQLException {
        return new ProjetDto(rs.getLong("id"), rs.getLong("organisation_id"), rs.getString("titre"),
                rs.getString("description"), rs.getBigDecimal("budget_previsionnel"),
                rs.getObject("objectif_familles", Integer.class), rs.getObject("date_debut", LocalDate.class),
                rs.getObject("date_fin", LocalDate.class), StatutProjet.valueOf(rs.getString("statut")));
    }
}
