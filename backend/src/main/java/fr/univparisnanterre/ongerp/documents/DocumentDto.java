package fr.univparisnanterre.ongerp.documents;

import java.time.OffsetDateTime;

public record DocumentDto(long id, long projetId, String nom, String typeMime,
                          long tailleOctets, OffsetDateTime dateAjout, Long auteurId) {}
