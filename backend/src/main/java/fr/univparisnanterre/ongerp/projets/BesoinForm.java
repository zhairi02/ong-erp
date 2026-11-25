package fr.univparisnanterre.ongerp.projets;

import jakarta.validation.constraints.*;
public record BesoinForm(@NotBlank @Size(max=120) String competence,
        @NotNull @Positive Integer effectifRequis) {}
