package fr.univparisnanterre.ongerp.projets;

import java.time.OffsetDateTime;
public record MissionDto(long id, long organisationId, long projetId, String titre,
        String description, OffsetDateTime debut, OffsetDateTime fin, String lieu,
        StatutMission statut) {}
