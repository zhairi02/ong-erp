package fr.univparisnanterre.ongerp.auth;

import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(basePackageClasses = AuthController.class)
public class AuthErreur {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> metier(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("erreur", e.getReason() == null ? "Erreur" : e.getReason()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> doublon() {
        return ResponseEntity.status(409).body(Map.of("erreur", "Compte deja existant ou operation impossible"));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<Map<String, String>> formulaire() {
        return ResponseEntity.badRequest().body(Map.of("erreur", "Champs manquants ou invalides"));
    }
}
