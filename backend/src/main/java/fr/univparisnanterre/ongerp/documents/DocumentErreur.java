package fr.univparisnanterre.ongerp.documents;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(basePackageClasses = DocumentController.class)
public class DocumentErreur {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> metier(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("erreur", e.getReason() == null ? "Erreur" : e.getReason()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> taille() {
        return ResponseEntity.status(413).body(Map.of("erreur", "Fichier trop volumineux"));
    }
}
