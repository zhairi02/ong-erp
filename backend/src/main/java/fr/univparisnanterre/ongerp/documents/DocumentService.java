package fr.univparisnanterre.ongerp.documents;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DocumentService {
    private static final long LIMITE = 8 * 1024 * 1024;
    private static final Map<String, String> TYPES = Map.of(
            "pdf", "application/pdf", "txt", "text/plain", "csv", "text/csv",
            "png", "image/png", "jpg", "image/jpeg", "jpeg", "image/jpeg",
            "docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    private final JdbcTemplate jdbc;
    private final OrganisationCourante organisation;

    public DocumentService(JdbcTemplate jdbc, OrganisationCourante organisation) {
        this.jdbc = jdbc;
        this.organisation = organisation;
    }

    private static final String COLONNES = "id, projet_id, nom_original, type_mime, taille_octets, created_at, auteur_id";

    public List<DocumentDto> lister(long projetId) {
        long org = organisation.id();
        verifierProjet(org, projetId);
        return jdbc.query("SELECT " + COLONNES + " FROM document_projet WHERE organisation_id = ? AND projet_id = ? ORDER BY created_at DESC, id DESC",
                (rs, n) -> lire(rs), org, projetId);
    }

    @Transactional
    public DocumentDto ajouter(long projetId, long auteurId, MultipartFile fichier) throws IOException {
        long org = organisation.id();
        verifierProjet(org, projetId);
        if (fichier.isEmpty() || fichier.getSize() > LIMITE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fichier vide ou superieur a 8 Mo");
        }
        String nom = nomValide(fichier.getOriginalFilename());
        String extension = nom.substring(nom.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        byte[] contenu = fichier.getBytes();
        long id = jdbc.queryForObject("""
                INSERT INTO document_projet(organisation_id, projet_id, auteur_id, nom_original,
                    chemin_stockage, type_mime, taille_octets, contenu)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id
                """, Long.class, org, projetId, auteurId, nom, "db:" + UUID.randomUUID(),
                TYPES.get(extension), (long) contenu.length, contenu);
        return trouver(org, id);
    }

    public record Fichier(DocumentDto document, byte[] contenu) {}

    public Fichier telecharger(long id) {
        var fichiers = jdbc.query("SELECT " + COLONNES + ", contenu FROM document_projet WHERE organisation_id = ? AND id = ?",
                (rs, n) -> new Fichier(lire(rs), rs.getBytes("contenu")), organisation.id(), id);
        if (fichiers.isEmpty() || fichiers.getFirst().contenu() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document introuvable");
        }
        return fichiers.getFirst();
    }

    public void supprimer(long id) {
        if (jdbc.update("DELETE FROM document_projet WHERE organisation_id = ? AND id = ?", organisation.id(), id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document introuvable");
        }
    }

    static String nomValide(String nom) {
        if (nom == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nom de fichier obligatoire");
        nom = nom.replace('\\', '/');
        nom = nom.substring(nom.lastIndexOf('/') + 1).trim();
        int point = nom.lastIndexOf('.');
        if (nom.length() > 255 || point <= 0 || nom.chars().anyMatch(Character::isISOControl)
                || !TYPES.containsKey(nom.substring(point + 1).toLowerCase(Locale.ROOT))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nom ou format de fichier non autorise");
        }
        return nom;
    }

    private DocumentDto trouver(long org, long id) {
        return jdbc.queryForObject("SELECT " + COLONNES + " FROM document_projet WHERE organisation_id = ? AND id = ?",
                (rs, n) -> lire(rs), org, id);
    }

    private void verifierProjet(long org, long id) {
        if (jdbc.queryForObject("SELECT count(*) FROM projet WHERE organisation_id = ? AND id = ?", Long.class, org, id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Projet introuvable");
        }
    }

    private DocumentDto lire(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new DocumentDto(rs.getLong("id"), rs.getLong("projet_id"), rs.getString("nom_original"),
                rs.getString("type_mime"), rs.getLong("taille_octets"), rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("auteur_id", Long.class));
    }
}
