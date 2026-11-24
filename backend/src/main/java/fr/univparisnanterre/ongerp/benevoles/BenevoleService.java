package fr.univparisnanterre.ongerp.benevoles;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BenevoleService {

    private final JdbcTemplate jdbc;
    private final OrganisationCourante organisation;

    public BenevoleService(JdbcTemplate jdbc, OrganisationCourante organisation) {
        this.jdbc = jdbc;
        this.organisation = organisation;
    }

    public List<BenevoleDto> lister() {
        long orgId = organisation.id();
        return jdbc.query("""
                SELECT id, nom, email, actif FROM benevole
                WHERE organisation_id = ? ORDER BY nom, id
                """, (rs, n) -> new BenevoleDto(
                rs.getLong("id"), rs.getString("nom"), rs.getString("email"),
                rs.getBoolean("actif"), competences(orgId, rs.getLong("id"))
        ), orgId);
    }

    public BenevoleDto trouver(long id) {
        long orgId = organisation.id();
        var resultats = jdbc.query("""
                SELECT id, nom, email, actif FROM benevole
                WHERE organisation_id = ? AND id = ?
                """, (rs, n) -> new BenevoleDto(
                rs.getLong("id"), rs.getString("nom"), rs.getString("email"),
                rs.getBoolean("actif"), competences(orgId, rs.getLong("id"))
        ), orgId, id);

        if (resultats.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Benevole introuvable");
        }
        return resultats.get(0);
    }

    @Transactional
    public BenevoleDto ajouter(BenevoleForm form) {
        long orgId = organisation.id();
        String email = normaliserEmail(form.email());
        verifierEmail(orgId, email, null);
        boolean actif = form.actif() == null || form.actif();

        Long id = jdbc.queryForObject("""
                INSERT INTO benevole (organisation_id, nom, email, actif)
                VALUES (?, ?, ?, ?) RETURNING id
                """, Long.class, orgId, form.nom().trim(), email, actif);
        enregistrerCompetences(orgId, id, form.competences());
        return trouver(id);
    }

    @Transactional
    public BenevoleDto modifier(long id, BenevoleForm form) {
        BenevoleDto ancien = trouver(id);
        long orgId = organisation.id();
        String email = normaliserEmail(form.email());
        verifierEmail(orgId, email, id);
        boolean actif = form.actif() == null ? ancien.actif() : form.actif();

        jdbc.update("""
                UPDATE benevole SET nom = ?, email = ?, actif = ?
                WHERE organisation_id = ? AND id = ?
                """, form.nom().trim(), email, actif, orgId, id);
        enregistrerCompetences(orgId, id, form.competences());
        if (!actif) {
            annulerMissionsFutures(orgId, id);
        }
        return trouver(id);
    }

    @Transactional
    public void desactiver(long id) {
        trouver(id);
        long orgId = organisation.id();
        jdbc.update("UPDATE benevole SET actif = FALSE WHERE organisation_id = ? AND id = ?",
                orgId, id);
        annulerMissionsFutures(orgId, id);
    }

    private void annulerMissionsFutures(long orgId, long id) {
        jdbc.update("""
                UPDATE affectation SET statut = 'ANNULEE'
                WHERE organisation_id = ? AND benevole_id = ? AND statut = 'CONFIRMEE'
                AND mission_id IN (
                    SELECT id FROM mission WHERE organisation_id = ? AND debut > NOW()
                )
                """, orgId, id, orgId);
    }

    private List<String> competences(long orgId, long benevoleId) {
        return jdbc.queryForList("""
                SELECT competence FROM competence_benevole
                WHERE organisation_id = ? AND benevole_id = ? ORDER BY competence
                """, String.class, orgId, benevoleId);
    }

    private void enregistrerCompetences(long orgId, long id, List<String> competences) {
        jdbc.update("DELETE FROM competence_benevole WHERE organisation_id = ? AND benevole_id = ?",
                orgId, id);
        if (competences == null) {
            return;
        }
        // Un doublon dans le formulaire ne doit pas creer deux competences.
        var valeurs = new LinkedHashSet<String>();
        for (String competence : competences) {
            String valeur = competence.trim().toLowerCase(Locale.ROOT);
            if (!valeur.isEmpty()) {
                valeurs.add(valeur);
            }
        }
        for (String valeur : valeurs) {
            jdbc.update("""
                    INSERT INTO competence_benevole (organisation_id, benevole_id, competence)
                    VALUES (?, ?, ?)
                    """, orgId, id, valeur);
        }
    }

    private String normaliserEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void verifierEmail(long orgId, String email, Long id) {
        if (email == null) {
            return;
        }
        Integer nombre = jdbc.queryForObject("""
                SELECT COUNT(*) FROM benevole
                WHERE organisation_id = ? AND LOWER(email) = LOWER(?)
                AND id <> ?
                """, Integer.class, orgId, email, id == null ? -1L : id);
        if (nombre != null && nombre > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email deja utilise");
        }
    }
}
