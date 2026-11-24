package fr.univparisnanterre.ongerp.finances;

import java.math.BigDecimal;

public record BilanFinancierDto(
        Long projetId,
        BigDecimal budgetPrevisionnel,
        BigDecimal totalDons,
        BigDecimal totalDepenses,
        BigDecimal soldeDonsMoinsDepenses,
        BigDecimal budgetMoinsDepenses
) {

    public static BilanFinancierDto calculer(Long projetId, BigDecimal budget,
                                             BigDecimal dons, BigDecimal depenses) {
        return new BilanFinancierDto(projetId, budget, dons, depenses,
                dons.subtract(depenses), budget.subtract(depenses));
    }
}
