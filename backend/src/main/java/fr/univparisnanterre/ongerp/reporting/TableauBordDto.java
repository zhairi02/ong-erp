package fr.univparisnanterre.ongerp.reporting;

import java.math.BigDecimal;

public record TableauBordDto(long projets, long projetsEnCours, long benevoles,
                             long benevolesActifs, long benevolesDisponibles, long missions, long missionsPlanifiees,
                             long missionsAVenir, long missionsEnCours, long missionsTerminees,
                             long missionsAnnulees, long affectationsConfirmees,
                             long placesRestantes, BigDecimal budgetPrevisionnel,
                             BigDecimal totalDons, BigDecimal totalDepenses,
                             BigDecimal solde, BigDecimal budgetRestant) {
}
