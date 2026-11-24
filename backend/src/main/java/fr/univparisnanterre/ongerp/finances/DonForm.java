package fr.univparisnanterre.ongerp.finances;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record DonForm(
        @NotNull Long projetId,
        Long donateurId,
        @NotNull @Digits(integer = 12, fraction = 2) BigDecimal montant,
        @NotNull LocalDate recuLe,
        @Size(max = 120) String reference
) {
}
