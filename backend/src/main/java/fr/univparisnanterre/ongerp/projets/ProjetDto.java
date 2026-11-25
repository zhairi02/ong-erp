package fr.univparisnanterre.ongerp.projets;

import java.math.BigDecimal;
import java.time.LocalDate;
public record ProjetDto(long id, long organisationId, String titre, String description,
        BigDecimal budgetPrevisionnel, Integer objectifFamilles, LocalDate dateDebut,
        LocalDate dateFin, StatutProjet statut) {}
