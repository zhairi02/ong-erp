package fr.univparisnanterre.ongerp.benevoles;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DisponibiliteService {

    private final JdbcTemplate jdbc;
    private final OrganisationCourante organisation;
    private final BenevoleService benevoles;

    public DisponibiliteService(JdbcTemplate jdbc, OrganisationCourante organisation,
                               BenevoleService benevoles) {
        this.jdbc = jdbc;
        this.organisation = organisation;
        this.benevoles = benevoles;
    }

    public List<DisponibiliteDto> lister(long benevoleId) {
        benevoles.trouver(benevoleId);
        return jdbc.query("""
                SELECT id, benevole_id, debut, fin FROM disponibilite
                WHERE organisation_id = ? AND benevole_id = ? ORDER BY debut
                """, (rs, n) -> lire(rs), organisation.id(), benevoleId);
    }

    @Transactional
    public DisponibiliteDto ajouter(long benevoleId, DisponibiliteForm form) {
        benevoles.verrouiller(organisation.id(), benevoleId);
        benevoles.trouver(benevoleId);
        if (!form.fin().isAfter(form.debut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fin doit suivre le debut");
        }
        long orgId = organisation.id();
        Integer chevauchements = jdbc.queryForObject("""
                SELECT COUNT(*) FROM disponibilite
                WHERE organisation_id = ? AND benevole_id = ?
                AND debut < ? AND fin > ?
                """, Integer.class, orgId, benevoleId, form.fin(), form.debut());
        if (chevauchements != null && chevauchements > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Creneau deja occupe");
        }
        Long id = jdbc.queryForObject("""
                INSERT INTO disponibilite (organisation_id, benevole_id, debut, fin)
                VALUES (?, ?, ?, ?) RETURNING id
                """, Long.class, orgId, benevoleId, form.debut(), form.fin());
        return new DisponibiliteDto(id, benevoleId, form.debut(), form.fin());
    }

    @Transactional
    public void supprimer(long benevoleId, long disponibiliteId) {
        long orgId = organisation.id();
        benevoles.verrouiller(orgId, benevoleId);
        benevoles.trouver(benevoleId);
        List<DisponibiliteDto> disponibilites = jdbc.query("""
                SELECT id, benevole_id, debut, fin FROM disponibilite
                WHERE organisation_id = ? AND benevole_id = ? AND id = ?
                """, (rs, n) -> lire(rs), orgId, benevoleId, disponibiliteId);
        if (disponibilites.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Disponibilite introuvable");
        }
        // On garde le creneau si une affectation confirmee en depend.
        Integer affectations = jdbc.queryForObject("""
                SELECT COUNT(*) FROM affectation a
                JOIN mission m ON m.id = a.mission_id AND m.organisation_id = a.organisation_id
                WHERE a.organisation_id = ? AND a.benevole_id = ?
                AND a.statut = 'CONFIRMEE' AND m.debut >= ? AND m.fin <= ?
                """, Integer.class, orgId, benevoleId,
                disponibilites.get(0).debut(), disponibilites.get(0).fin());
        if (affectations != null && affectations > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Creneau utilise par une mission");
        }
        jdbc.update("""
                DELETE FROM disponibilite WHERE organisation_id = ? AND benevole_id = ? AND id = ?
                """, orgId, benevoleId, disponibiliteId);
    }

    private DisponibiliteDto lire(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new DisponibiliteDto(rs.getLong("id"), rs.getLong("benevole_id"),
                rs.getObject("debut", OffsetDateTime.class),
                rs.getObject("fin", OffsetDateTime.class));
    }
}
