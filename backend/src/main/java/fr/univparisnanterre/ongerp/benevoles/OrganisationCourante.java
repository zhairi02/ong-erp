package fr.univparisnanterre.ongerp.benevoles;

import fr.univparisnanterre.ongerp.auth.ComptePrincipal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class OrganisationCourante {

    private final JdbcTemplate jdbc;
    private final String slug;
    private final Environment environnement;

    public OrganisationCourante(JdbcTemplate jdbc,
                                @Value("${ong.demo.organisation:ong-demo}") String slug,
                                Environment environnement) {
        this.jdbc = jdbc;
        this.slug = slug;
        this.environnement = environnement;
    }

    public Long id() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof ComptePrincipal compte) {
            return compte.organisationId();
        }
        if (!environnement.acceptsProfiles(Profiles.of("demo"))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Connexion requise");
        }
        // Le profil demo reste disponible pour les anciens tests.
        var ids = jdbc.queryForList("SELECT id FROM organisation WHERE slug = ?", Long.class, slug);
        if (ids.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Organisation introuvable");
        }
        return ids.get(0);
    }
}
