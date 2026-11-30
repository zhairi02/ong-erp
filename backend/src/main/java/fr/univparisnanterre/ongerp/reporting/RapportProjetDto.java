package fr.univparisnanterre.ongerp.reporting;

import java.math.BigDecimal;

public record RapportProjetDto(long projetId, String titre, String statut,
                              BigDecimal budgetPrevisionnel, BigDecimal totalDons,
                              BigDecimal totalDepenses, BigDecimal solde,
                              BigDecimal budgetRestant, long missions,
                              long missionsPlanifiees, long missionsAVenir,
                              long missionsEnCours, long missionsTerminees, long missionsAnnulees,
                              long affectationsConfirmees, long placesRestantes) {
}
