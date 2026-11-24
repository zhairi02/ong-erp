package fr.univparisnanterre.ongerp.finances;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DepenseServiceTest {

    private static final LocalDate DATE = LocalDate.of(2026, 11, 21);

    private JdbcTemplate jdbc;
    private ProjetVerification projets;
    private DepenseService service;

    @BeforeEach
    void preparer() {
        jdbc = mock(JdbcTemplate.class);
        projets = mock(ProjetVerification.class);
        OrganisationCourante organisation = mock(OrganisationCourante.class);
        when(organisation.id()).thenReturn(1L);
        service = new DepenseService(jdbc, organisation, projets);
    }

    @Test
    void enregistreUneDepense() {
        when(jdbc.queryForObject(contains("INSERT INTO depense"), eq(Long.class), eq(1L), eq(7L),
                eq("Location camion"), eq(new BigDecimal("350.00")), eq(DATE))).thenReturn(10L);

        DepenseDto depense = service.enregistrer(
                new DepenseForm(7L, "  Location camion ", new BigDecimal("350"), DATE));

        assertEquals(new DepenseDto(10L, 7L, "Location camion", new BigDecimal("350.00"), DATE), depense);
        verify(projets).verifierExiste(1L, 7L);
    }

    @Test
    void refuseUneDepenseNegative() {
        DepenseForm form = new DepenseForm(7L, "Essence", new BigDecimal("-5"), DATE);

        ResponseStatusException erreur = assertThrows(ResponseStatusException.class,
                () -> service.enregistrer(form));
        assertEquals(HttpStatus.BAD_REQUEST, erreur.getStatusCode());
        verifyNoInteractions(jdbc);
    }

    @Test
    void refuseUneDepenseSurUnProjetInconnu() {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Projet introuvable"))
                .when(projets).verifierExiste(1L, 99L);
        DepenseForm form = new DepenseForm(99L, "Essence", new BigDecimal("30"), DATE);

        ResponseStatusException erreur = assertThrows(ResponseStatusException.class,
                () -> service.enregistrer(form));
        assertEquals(HttpStatus.NOT_FOUND, erreur.getStatusCode());
        verifyNoInteractions(jdbc);
    }

    @Test
    void refuseUneDepenseInconnue() {
        ResponseStatusException erreur = assertThrows(ResponseStatusException.class,
                () -> service.trouver(404));
        assertEquals(HttpStatus.NOT_FOUND, erreur.getStatusCode());
    }
}
