package fr.univparisnanterre.ongerp.finances;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DonDto(Long id, Long projetId, Long donateurId, BigDecimal montant,
                     LocalDate recuLe, String reference) {
}
