package fr.univparisnanterre.ongerp.finances;

import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class Montants {

    private Montants() {
    }

    static BigDecimal verifier(BigDecimal montant) {
        if (montant == null || montant.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le montant doit etre positif");
        }
        if (montant.scale() > 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Deux decimales maximum");
        }
        return montant.setScale(2);
    }
}
