package fr.univparisnanterre.ongerp.finances;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BilanServiceTest {

    private JdbcTemplate jdbc;
    private BilanService service;

    @BeforeEach
    void preparer() {
        jdbc = mock(JdbcTemplate.class);
        OrganisationCourante organisation = mock(OrganisationCourante.class);
        when(organisation.id()).thenReturn(1L);
        service = new BilanService(jdbc, organisation);
    }

    @Test
    void calculeLesTotauxEtLesSoldes() {
        when(jdbc.queryForList(anyString(), eq(BigDecimal.class), eq(1L), eq(7L)))
                .thenReturn(List.of(new BigDecimal("20000.00")));
        when(jdbc.queryForObject(contains("FROM don"), eq(BigDecimal.class), eq(1L), eq(7L)))
                .thenReturn(new BigDecimal("2000.00"));
        when(jdbc.queryForObject(contains("FROM depense"), eq(BigDecimal.class), eq(1L), eq(7L)))
                .thenReturn(new BigDecimal("350.00"));

        BilanFinancierDto bilan = service.bilan(7);

        assertEquals(new BigDecimal("20000.00"), bilan.budgetPrevisionnel());
        assertEquals(new BigDecimal("2000.00"), bilan.totalDons());
        assertEquals(new BigDecimal("350.00"), bilan.totalDepenses());
        assertEquals(new BigDecimal("1650.00"), bilan.soldeDonsMoinsDepenses());
        assertEquals(new BigDecimal("19650.00"), bilan.budgetMoinsDepenses());
    }

    @Test
    void leSoldePeutEtreNegatif() {
        BilanFinancierDto bilan = BilanFinancierDto.calculer(7L, new BigDecimal("1000.00"),
                new BigDecimal("100.00"), new BigDecimal("250.10"));

        assertEquals(new BigDecimal("-150.10"), bilan.soldeDonsMoinsDepenses());
        assertEquals(new BigDecimal("749.90"), bilan.budgetMoinsDepenses());
    }

    @Test
    void refuseUnProjetIntrouvable() {
        when(jdbc.queryForList(anyString(), eq(BigDecimal.class), eq(1L), eq(99L)))
                .thenReturn(List.of());

        ResponseStatusException erreur = assertThrows(ResponseStatusException.class,
                () -> service.bilan(99));
        assertEquals(HttpStatus.NOT_FOUND, erreur.getStatusCode());
    }
}
