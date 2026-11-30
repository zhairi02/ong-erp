package fr.univparisnanterre.ongerp.reporting;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReportingServiceTest {
    @Test
    void tableauVide() {
        var total = ReportingService.totaliser(List.of(), 0, 0, 0);
        assertEquals(0, total.projets());
        assertEquals(BigDecimal.ZERO, total.solde());
        assertEquals(0, total.placesRestantes());
    }

    @Test
    void totalisePlusieursProjets() {
        var p = projet(1, "A", "EN_COURS", "2000", "500", "350");
        var q = projet(2, "B", "BROUILLON", "1000", "100", "200");
        var total = ReportingService.totaliser(List.of(p, q), 5, 3, 2);
        assertEquals(2, total.projets());
        assertEquals(1, total.projetsEnCours());
        assertEquals(3, total.benevolesActifs());
        assertEquals(2, total.benevolesDisponibles());
        assertEquals(4, total.missions());
        assertEquals(6, total.placesRestantes());
        assertEquals(new BigDecimal("600"), total.totalDons());
        assertEquals(new BigDecimal("550"), total.totalDepenses());
        assertEquals(new BigDecimal("50"), total.solde());
        assertEquals(new BigDecimal("2450"), total.budgetRestant());
    }

    @Test
    void exportCsvAvecTitreEtMontants() {
        var p = projet(1, "Colis; \"hiver\"", "EN_COURS", "2000", "500", "350");
        String csv = ExportCsv.projets(List.of(p));
        assertTrue(csv.startsWith("id;titre;statut;"));
        assertTrue(csv.contains("1;\"Colis; \"\"hiver\"\"\";\"EN_COURS\";2000;500;350;150;1650;"));
        assertEquals("\"' =2+2\"", ExportCsv.texte(" =2+2"));
        assertEquals(1, ExportCsv.projets(List.of()).lines().count());
    }

    private RapportProjetDto projet(long id, String titre, String statut, String b, String d, String e) {
        BigDecimal budget = new BigDecimal(b), dons = new BigDecimal(d), depenses = new BigDecimal(e);
        return new RapportProjetDto(id, titre, statut, budget, dons, depenses, dons.subtract(depenses),
                budget.subtract(depenses), 2, 1, 1, 0, 1, 0, 1, 3);
    }
}
