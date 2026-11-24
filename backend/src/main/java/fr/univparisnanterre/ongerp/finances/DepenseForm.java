package fr.univparisnanterre.ongerp.finances;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record DepenseForm(
        @NotNull Long projetId,
        @NotBlank @Size(max = 200) String libelle,
        @NotNull @Digits(integer = 12, fraction = 2) BigDecimal montant,
        @NotNull LocalDate depenseeLe
) {
}
