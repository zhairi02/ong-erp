package fr.univparisnanterre.ongerp.projets;

import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;
public record MissionForm(@NotBlank @Size(max=200) String titre, String description,
        @NotNull OffsetDateTime debut, @NotNull OffsetDateTime fin,
        @Size(max=200) String lieu, StatutMission statut) {}
