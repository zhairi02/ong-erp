package fr.univparisnanterre.ongerp.auth;

import java.util.Locale;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@Profile("!demo")
public class ComptesConnexion implements UserDetailsService {
    private final JdbcTemplate jdbc;

    public ComptesConnexion(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private record Ligne(long id, long organisationId, int revision, String hash, boolean actif) {}

    @Override
    public UserDetails loadUserByUsername(String identifiant) {
        String[] parties = identifiant.trim().toLowerCase(Locale.ROOT).split(":", 2);
        if (parties.length != 2 || parties[0].isBlank() || parties[1].isBlank()) {
            throw new UsernameNotFoundException("Identifiants invalides");
        }
        var comptes = jdbc.query("""
                SELECT u.id, u.organisation_id, u.revision_auth, u.password_hash, u.actif
                FROM utilisateur u JOIN organisation o ON o.id = u.organisation_id
                WHERE o.slug = ? AND lower(u.email) = ?
                """, (rs, n) -> new Ligne(rs.getLong("id"), rs.getLong("organisation_id"),
                rs.getInt("revision_auth"), rs.getString("password_hash"), rs.getBoolean("actif")),
                parties[0], parties[1]);
        if (comptes.size() != 1) {
            throw new UsernameNotFoundException("Identifiants invalides");
        }
        Ligne compte = comptes.getFirst();
        var roles = jdbc.queryForList("""
                SELECT role_code FROM utilisateur_role WHERE organisation_id = ? AND utilisateur_id = ?
                """, String.class, compte.organisationId(), compte.id());
        return new ComptePrincipal(compte.id(), compte.organisationId(), compte.revision(),
                parties[0] + ":" + parties[1], compte.hash(), compte.actif(), roles);
    }

    public boolean sessionValide(ComptePrincipal compte) {
        Boolean valide = jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM utilisateur WHERE id = ? AND organisation_id = ?
                AND actif = true AND revision_auth = ?)
                """, Boolean.class, compte.id(), compte.organisationId(), compte.revision());
        return Boolean.TRUE.equals(valide);
    }
}
