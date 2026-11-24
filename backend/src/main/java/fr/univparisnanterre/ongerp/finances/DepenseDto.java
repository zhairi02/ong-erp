package fr.univparisnanterre.ongerp.finances;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DepenseDto(Long id, Long projetId, String libelle, BigDecimal montant,
                         LocalDate depenseeLe) {
}
