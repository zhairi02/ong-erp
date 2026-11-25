package fr.univparisnanterre.ongerp.projets;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record ProjetForm(@NotBlank @Size(max=200) String titre, String description,
        @NotNull @PositiveOrZero @Digits(integer=12, fraction=2) BigDecimal budgetPrevisionnel,
        @PositiveOrZero Integer objectifFamilles, LocalDate dateDebut, LocalDate dateFin,
        StatutProjet statut) {}
