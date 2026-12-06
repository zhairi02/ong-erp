package fr.univparisnanterre.ongerp.documents;

import fr.univparisnanterre.ongerp.auth.ComptePrincipal;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@Profile("!demo")
@RequestMapping("/api/v1")
public class DocumentController {
    private final DocumentService documents;

    public DocumentController(DocumentService documents) { this.documents = documents; }

    @GetMapping("/projets/{id}/documents")
    public List<DocumentDto> lister(@PathVariable long id) { return documents.lister(id); }

    @PostMapping(value = "/projets/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentDto> ajouter(@PathVariable long id, @RequestParam("fichier") MultipartFile fichier,
                                               @AuthenticationPrincipal ComptePrincipal compte) throws IOException {
        return ResponseEntity.status(201).body(documents.ajouter(id, compte.id(), fichier));
    }

    @GetMapping("/documents/{id}/telecharger")
    public ResponseEntity<byte[]> telecharger(@PathVariable long id) {
        var fichier = documents.telecharger(id);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(fichier.document().nom(), StandardCharsets.UTF_8).build().toString())
                .body(fichier.contenu());
    }

    @DeleteMapping("/documents/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable long id) {
        documents.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
