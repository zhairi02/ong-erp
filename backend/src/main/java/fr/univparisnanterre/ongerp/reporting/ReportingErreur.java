package fr.univparisnanterre.ongerp.reporting;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(basePackageClasses = ReportingController.class)
public class ReportingErreur {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> erreurMetier(ResponseStatusException erreur) {
        return ResponseEntity.status(erreur.getStatusCode())
                .body(Map.of("erreur", erreur.getReason() == null ? "Erreur" : erreur.getReason()));
    }
}
