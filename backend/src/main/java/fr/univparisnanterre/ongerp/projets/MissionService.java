package fr.univparisnanterre.ongerp.projets;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MissionService {
    private final JdbcTemplate jdbc;
    private final OrganisationCourante organisation;
    private final ProjetService projets;

    public MissionService(JdbcTemplate jdbc, OrganisationCourante organisation, ProjetService projets) {
        this.jdbc = jdbc;
        this.organisation = organisation;
        this.projets = projets;
    }

    public List<MissionDto> listerToutes() {
        return jdbc.query("SELECT * FROM mission WHERE organisation_id = ? ORDER BY debut, id", this::versDto, organisation.id());
    }

    public List<MissionDto> lister(long projetId) {
        long org = organisation.id();
        projets.trouver(org, projetId);
        return jdbc.query("SELECT * FROM mission WHERE organisation_id = ? AND projet_id = ? ORDER BY debut, id",
                this::versDto, org, projetId);
    }

    public MissionDto trouver(long id) {
        return trouver(organisation.id(), id, false);
    }

    MissionDto trouver(long org, long id, boolean verrouiller) {
        // Meme verrou que le module affectations.
        var missions = jdbc.query("SELECT * FROM mission WHERE organisation_id = ? AND id = ?"
                + (verrouiller ? " FOR UPDATE" : ""), this::versDto, org, id);
        if (missions.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Mission introuvable");
        return missions.getFirst();
    }

    @Transactional
    public MissionDto ajouter(long projetId, MissionForm form) {
        verifier(form);
        long org = organisation.id();
        projets.trouver(org, projetId);
        var statut = form.statut() == null ? StatutMission.PLANIFIEE : form.statut();
        long id = jdbc.queryForObject("""
                INSERT INTO mission (organisation_id, projet_id, titre, description, debut, fin, lieu, statut)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id
                """, Long.class, org, projetId, form.titre().trim(), form.description(),
                form.debut(), form.fin(), form.lieu(), statut.name());
        return trouver(org, id, false);
    }

    @Transactional
    public MissionDto modifier(long id, MissionForm form) {
        verifier(form);
        long org = organisation.id();
        var ancienne = trouver(org, id, true);
        var statut = form.statut() == null ? ancienne.statut() : form.statut();
        if (!ancienne.debut().isEqual(form.debut()) || !ancienne.fin().isEqual(form.fin())) {
            int nombre = jdbc.queryForObject("""
                    SELECT COUNT(*) FROM affectation WHERE organisation_id = ? AND mission_id = ?
                    AND statut = 'CONFIRMEE'
                    """, Integer.class, org, id);
            if (nombre > 0) throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Annuler les affectations confirmees avant de modifier les horaires");
        }
        jdbc.update("""
                UPDATE mission SET titre = ?, description = ?, debut = ?, fin = ?, lieu = ?, statut = ?
                WHERE organisation_id = ? AND id = ?
                """, form.titre().trim(), form.description(), form.debut(), form.fin(), form.lieu(),
                statut.name(), org, id);
        if (statut == StatutMission.ANNULEE) {
            jdbc.update("UPDATE affectation SET statut = 'ANNULEE' WHERE organisation_id = ? AND mission_id = ? AND statut = 'CONFIRMEE'", org, id);
        }
        return trouver(org, id, false);
    }

    private void verifier(MissionForm form) {
        if (form.titre() == null || form.titre().isBlank() || form.debut() == null || form.fin() == null
                || !form.fin().isAfter(form.debut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Titre ou horaires invalides");
        }
    }

    private MissionDto versDto(ResultSet rs, int n) throws SQLException {
        return new MissionDto(rs.getLong("id"), rs.getLong("organisation_id"), rs.getLong("projet_id"),
                rs.getString("titre"), rs.getString("description"), rs.getObject("debut", OffsetDateTime.class),
                rs.getObject("fin", OffsetDateTime.class), rs.getString("lieu"),
                StatutMission.valueOf(rs.getString("statut")));
    }
}
