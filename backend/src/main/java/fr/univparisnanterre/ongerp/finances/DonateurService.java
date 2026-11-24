package fr.univparisnanterre.ongerp.finances;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DonateurService {

    private final JdbcTemplate jdbc;
    private final OrganisationCourante organisation;

    public DonateurService(JdbcTemplate jdbc, OrganisationCourante organisation) {
        this.jdbc = jdbc;
        this.organisation = organisation;
    }

    public List<DonateurDto> lister() {
        return jdbc.query("""
                SELECT id, nom, email, organisation FROM donateur
                WHERE organisation_id = ? ORDER BY nom, id
                """, (rs, n) -> new DonateurDto(rs.getLong("id"), rs.getString("nom"),
                rs.getString("email"), rs.getString("organisation")), organisation.id());
    }

    public DonateurDto trouver(long id) {
        var resultats = jdbc.query("""
                SELECT id, nom, email, organisation FROM donateur
                WHERE organisation_id = ? AND id = ?
                """, (rs, n) -> new DonateurDto(rs.getLong("id"), rs.getString("nom"),
                rs.getString("email"), rs.getString("organisation")), organisation.id(), id);
        if (resultats.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Donateur introuvable");
        }
        return resultats.get(0);
    }

    public DonateurDto ajouter(DonateurForm form) {
        String email = normaliserEmail(form.email());
        String structure = texteOuNull(form.organisation());
        Long id = jdbc.queryForObject("""
                INSERT INTO donateur (organisation_id, nom, email, organisation)
                VALUES (?, ?, ?, ?) RETURNING id
                """, Long.class, organisation.id(), form.nom().trim(), email, structure);
        return new DonateurDto(id, form.nom().trim(), email, structure);
    }

    public DonateurDto modifier(long id, DonateurForm form) {
        trouver(id);
        String email = normaliserEmail(form.email());
        String structure = texteOuNull(form.organisation());
        jdbc.update("""
                UPDATE donateur SET nom = ?, email = ?, organisation = ?
                WHERE organisation_id = ? AND id = ?
                """, form.nom().trim(), email, structure, organisation.id(), id);
        return new DonateurDto(id, form.nom().trim(), email, structure);
    }

    private String normaliserEmail(String email) {
        String valeur = texteOuNull(email);
        return valeur == null ? null : valeur.toLowerCase(Locale.ROOT);
    }

    private String texteOuNull(String texte) {
        if (texte == null || texte.isBlank()) {
            return null;
        }
        return texte.trim();
    }
}
