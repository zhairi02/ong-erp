package fr.univparisnanterre.ongerp.benevoles;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class OrganisationCourante {

    private final JdbcTemplate jdbc;
    private final String slug;

    public OrganisationCourante(JdbcTemplate jdbc,
                                @Value("${ong.demo.organisation:ong-demo}") String slug) {
        this.jdbc = jdbc;
        this.slug = slug;
    }

    public Long id() {
        // Pour le rendu, on travaille avec une seule ONG de demonstration.
        var ids = jdbc.queryForList("SELECT id FROM organisation WHERE slug = ?", Long.class, slug);
        if (ids.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Organisation introuvable");
        }
        return ids.get(0);
    }
}
