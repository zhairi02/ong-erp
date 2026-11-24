package fr.univparisnanterre.ongerp.finances;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DonServiceTest {

    private static final LocalDate DATE = LocalDate.of(2026, 11, 20);

    private JdbcTemplate jdbc;
    private ProjetVerification projets;
    private DonateurService donateurs;
    private DonService service;

    @BeforeEach
    void preparer() {
        jdbc = mock(JdbcTemplate.class);
        projets = mock(ProjetVerification.class);
        donateurs = mock(DonateurService.class);
        OrganisationCourante organisation = mock(OrganisationCourante.class);
        when(organisation.id()).thenReturn(1L);
        service = new DonService(jdbc, organisation, projets, donateurs);
    }

    @Test
    void enregistreUnDonValide() {
        when(donateurs.trouver(3)).thenReturn(new DonateurDto(3L, "Fondation A", null, null));
        when(jdbc.queryForObject(contains("INSERT INTO don"), eq(Long.class), eq(1L), eq(7L),
                eq(3L), eq(new BigDecimal("150.50")), eq(DATE), eq("VIR-001"))).thenReturn(42L);

        DonDto don = service.enregistrer(new DonForm(7L, 3L, new BigDecimal("150.5"), DATE, " VIR-001 "));

        assertEquals(new DonDto(42L, 7L, 3L, new BigDecimal("150.50"), DATE, "VIR-001"), don);
        verify(projets).verifierExiste(1L, 7L);
    }

    @Test
    void enregistreUnDonAnonyme() {
        when(jdbc.queryForObject(contains("INSERT INTO don"), eq(Long.class), eq(1L), eq(7L),
                isNull(), eq(new BigDecimal("20.00")), eq(DATE), isNull())).thenReturn(5L);

        DonDto don = service.enregistrer(new DonForm(7L, null, new BigDecimal("20"), DATE, null));

        assertEquals(5L, don.id());
        verifyNoInteractions(donateurs);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-10"})
    void refuseUnMontantNulOuNegatif(String montant) {
        DonForm form = new DonForm(7L, null, new BigDecimal(montant), DATE, null);

        ResponseStatusException erreur = assertThrows(ResponseStatusException.class,
                () -> service.enregistrer(form));
        assertEquals(HttpStatus.BAD_REQUEST, erreur.getStatusCode());
        verifyNoInteractions(jdbc);
    }

    @Test
    void refuseUnProjetInexistantOuDUneAutreOrganisation() {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Projet introuvable"))
                .when(projets).verifierExiste(1L, 99L);
        DonForm form = new DonForm(99L, null, new BigDecimal("50"), DATE, null);

        ResponseStatusException erreur = assertThrows(ResponseStatusException.class,
                () -> service.enregistrer(form));
        assertEquals(HttpStatus.NOT_FOUND, erreur.getStatusCode());
        verifyNoInteractions(jdbc);
    }

    @Test
    void refuseUnDonateurInconnu() {
        when(donateurs.trouver(8)).thenThrow(
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Donateur introuvable"));
        DonForm form = new DonForm(7L, 8L, new BigDecimal("50"), DATE, null);

        ResponseStatusException erreur = assertThrows(ResponseStatusException.class,
                () -> service.enregistrer(form));
        assertEquals(HttpStatus.NOT_FOUND, erreur.getStatusCode());
        verifyNoInteractions(jdbc);
    }

    @Test
    void laVerificationDuProjetFiltreParOrganisation() {
        JdbcTemplate base = mock(JdbcTemplate.class);
        when(base.queryForObject(anyString(), eq(Integer.class), eq(1L), eq(12L))).thenReturn(0);

        ResponseStatusException erreur = assertThrows(ResponseStatusException.class,
                () -> new ProjetVerification(base).verifierExiste(1L, 12L));
        assertEquals(HttpStatus.NOT_FOUND, erreur.getStatusCode());
        verify(base).queryForObject(contains("organisation_id = ?"), eq(Integer.class), eq(1L), eq(12L));
    }
}
