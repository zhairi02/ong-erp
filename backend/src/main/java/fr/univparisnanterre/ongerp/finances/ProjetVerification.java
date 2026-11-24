package fr.univparisnanterre.ongerp.finances;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ProjetVerification {

    private final JdbcTemplate jdbc;

    public ProjetVerification(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void verifierExiste(long orgId, long projetId) {
        // Un projet d'une autre ONG est traite comme introuvable.
        Integer nombre = jdbc.queryForObject(
                "SELECT COUNT(*) FROM projet WHERE organisation_id = ? AND id = ?",
                Integer.class, orgId, projetId);
        if (nombre == null || nombre == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Projet introuvable");
        }
    }
}
