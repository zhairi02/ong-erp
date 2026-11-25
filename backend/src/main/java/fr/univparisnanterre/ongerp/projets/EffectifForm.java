package fr.univparisnanterre.ongerp.projets;

import jakarta.validation.constraints.*;
public record EffectifForm(@NotNull @Positive Integer effectifRequis) {}
