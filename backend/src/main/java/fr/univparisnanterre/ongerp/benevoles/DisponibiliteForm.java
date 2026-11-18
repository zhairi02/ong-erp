package fr.univparisnanterre.ongerp.benevoles;

import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public record DisponibiliteForm(
        @NotNull OffsetDateTime debut,
        @NotNull OffsetDateTime fin
) {
}
