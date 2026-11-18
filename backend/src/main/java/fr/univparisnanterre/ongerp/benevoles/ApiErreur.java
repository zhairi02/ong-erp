package fr.univparisnanterre.ongerp.benevoles;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(basePackageClasses = BenevoleController.class)
public class ApiErreur {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> erreurMetier(ResponseStatusException erreur) {
        return ResponseEntity.status(erreur.getStatusCode())
                .body(Map.of("erreur", erreur.getReason() == null ? "Erreur" : erreur.getReason()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> erreurBase(DataIntegrityViolationException erreur) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("erreur", "Operation impossible, donnees deja utilisees ou liees"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> erreurFormulaire(MethodArgumentNotValidException erreur) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("erreur", "Champs manquants ou invalides"));
    }
}
