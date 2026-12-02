package fr.univparisnanterre.ongerp.auth;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("!demo")
@RequestMapping("/api/v1/utilisateurs/{id}/benevole")
public class LiaisonBenevoleController {
    private final JdbcTemplate jdbc;
    private final OrganisationCourante organisation;

    public LiaisonBenevoleController(JdbcTemplate jdbc, OrganisationCourante organisation) {
        this.jdbc = jdbc;
        this.organisation = organisation;
    }

    public record Liaison(Long benevoleId) {}

    @GetMapping
    public Liaison trouver(@PathVariable long id) {
        long org = organisation.id();
        verifierCompte(org, id);
        var ids = jdbc.queryForList("SELECT id FROM benevole WHERE organisation_id = ? AND utilisateur_id = ?", Long.class, org, id);
        return new Liaison(ids.isEmpty() ? null : ids.getFirst());
    }

    @PutMapping
    @Transactional
    public Liaison modifier(@PathVariable long id, @RequestBody Liaison form) {
        long org = organisation.id();
        jdbc.queryForObject("SELECT id FROM organisation WHERE id = ? FOR UPDATE", Long.class, org);
        verifierCompte(org, id);
        if (form.benevoleId() != null) {
            if (jdbc.queryForObject("SELECT count(*) FROM utilisateur_role WHERE organisation_id = ? AND utilisateur_id = ? AND role_code = 'BENEVOLE'", Long.class, org, id) == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le compte doit avoir le role BENEVOLE");
            }
            var profils = jdbc.query("SELECT utilisateur_id FROM benevole WHERE organisation_id = ? AND id = ? AND actif FOR UPDATE",
                    (rs, n) -> rs.getObject("utilisateur_id", Long.class), org, form.benevoleId());
            if (profils.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Benevole actif introuvable");
            if (profils.getFirst() != null && profils.getFirst() != id) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Profil deja associe a un autre compte");
            }
        }
        jdbc.update("UPDATE benevole SET utilisateur_id = NULL WHERE organisation_id = ? AND utilisateur_id = ?", org, id);
        if (form.benevoleId() != null) {
            jdbc.update("UPDATE benevole SET utilisateur_id = ? WHERE organisation_id = ? AND id = ?", id, org, form.benevoleId());
        }
        return form;
    }

    private void verifierCompte(long org, long id) {
        if (jdbc.queryForObject("SELECT count(*) FROM utilisateur WHERE organisation_id = ? AND id = ?", Long.class, org, id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable");
        }
    }
}
