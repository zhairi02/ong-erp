package fr.univparisnanterre.ongerp.benevoles;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AffectationForm(
        @NotNull Long benevoleId,
        @Size(max = 120) String competence
) {
}
