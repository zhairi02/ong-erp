package fr.univparisnanterre.ongerp.auth;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Profile("!demo")
public class CompteService {
    private static final Set<String> ROLES = Set.of("ADMIN", "CHEF_PROJET", "FINANCIER", "COORDINATEUR", "BENEVOLE");
    private final JdbcTemplate jdbc;
    private final OrganisationCourante organisation;
    private final PasswordEncoder encoder;

    public CompteService(JdbcTemplate jdbc, OrganisationCourante organisation, PasswordEncoder encoder) {
        this.jdbc = jdbc;
        this.organisation = organisation;
        this.encoder = encoder;
    }

    private record Ligne(long id, String email, String nom, boolean actif) {}

    private List<Ligne> lignes(long org, Long id) {
        String sql = "SELECT id, email, nom_affiche, actif FROM utilisateur WHERE organisation_id = ?";
        if (id != null) sql += " AND id = ?";
        sql += " ORDER BY nom_affiche, id";
        return jdbc.query(sql, (rs, n) -> new Ligne(rs.getLong("id"), rs.getString("email"),
                rs.getString("nom_affiche"), rs.getBoolean("actif")),
                id == null ? new Object[]{org} : new Object[]{org, id});
    }

    private CompteDto dto(long org, Ligne ligne) {
        var roles = jdbc.queryForList("""
                SELECT role_code FROM utilisateur_role WHERE organisation_id = ? AND utilisateur_id = ? ORDER BY role_code
                """, String.class, org, ligne.id());
        return new CompteDto(ligne.id(), ligne.email(), ligne.nom(), ligne.actif(), roles);
    }

    public List<CompteDto> lister() {
        long org = organisation.id();
        return lignes(org, null).stream().map(ligne -> dto(org, ligne)).toList();
    }

    public CompteDto trouver(long id) {
        long org = organisation.id();
        var resultat = lignes(org, id);
        if (resultat.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable");
        return dto(org, resultat.getFirst());
    }

    @Transactional
    public CompteDto ajouter(CompteForm form) {
        long org = organisation.id();
        verifierRoles(form.roles());
        String hash = encoder.encode(verifierMotDePasse(form.motDePasse()));
        long id = jdbc.queryForObject("""
                INSERT INTO utilisateur(organisation_id, email, nom_affiche, password_hash, actif)
                VALUES (?, ?, ?, ?, ?) RETURNING id
                """, Long.class, org, form.email().trim().toLowerCase(Locale.ROOT), form.nom().trim(), hash, form.actif());
        enregistrerRoles(org, id, form.roles());
        return trouver(id);
    }

    @Transactional
    public CompteDto modifier(long id, CompteForm form) {
        long org = organisation.id();
        verifierRoles(form.roles());
        // On verrouille l'organisation pour ne pas supprimer les deux derniers admins en meme temps.
        jdbc.queryForObject("SELECT id FROM organisation WHERE id = ? FOR UPDATE", Long.class, org);
        CompteDto avant = trouver(id);
        if (avant.actif() && avant.roles().contains("ADMIN") && (!form.actif() || !form.roles().contains("ADMIN"))) {
            Long admins = jdbc.queryForObject("""
                    SELECT count(*) FROM utilisateur u JOIN utilisateur_role r
                    ON r.organisation_id = u.organisation_id AND r.utilisateur_id = u.id
                    WHERE u.organisation_id = ? AND u.actif = true AND r.role_code = 'ADMIN'
                    """, Long.class, org);
            if (admins <= 1) throw new ResponseStatusException(HttpStatus.CONFLICT, "Il faut conserver un administrateur actif");
        }
        String hash = form.motDePasse() == null || form.motDePasse().isEmpty() ? null
                : encoder.encode(verifierMotDePasse(form.motDePasse()));
        jdbc.update("""
                UPDATE utilisateur SET email = ?, nom_affiche = ?, actif = ?,
                password_hash = COALESCE(?, password_hash), revision_auth = revision_auth + 1
                WHERE organisation_id = ? AND id = ?
                """, form.email().trim().toLowerCase(Locale.ROOT), form.nom().trim(), form.actif(), hash, org, id);
        jdbc.update("DELETE FROM utilisateur_role WHERE organisation_id = ? AND utilisateur_id = ?", org, id);
        enregistrerRoles(org, id, form.roles());
        return trouver(id);
    }

    private void verifierRoles(List<String> roles) {
        if (roles == null || roles.isEmpty() || !ROLES.containsAll(roles)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Roles invalides");
        }
    }

    private void enregistrerRoles(long org, long id, List<String> roles) {
        for (String role : roles.stream().distinct().toList()) {
            jdbc.update("INSERT INTO utilisateur_role(organisation_id, utilisateur_id, role_code) VALUES (?, ?, ?)", org, id, role);
        }
    }

    public static String verifierMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 12 || motDePasse.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mot de passe : 12 caracteres minimum et 72 octets maximum");
        }
        return motDePasse;
    }
}
