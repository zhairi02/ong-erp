package fr.univparisnanterre.ongerp.benevoles;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AffectationServiceTest {

    @Test
    void onNePeutPasAffecterSurUneMissionInexistante() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        OrganisationCourante organisation = mock(OrganisationCourante.class);
        BenevoleService benevoles = mock(BenevoleService.class);
        when(organisation.id()).thenReturn(1L);

        AffectationService service = new AffectationService(jdbc, organisation, benevoles);
        ResponseStatusException erreur = assertThrows(ResponseStatusException.class,
                () -> service.affecter(999, new AffectationForm(1L, "logistique")));
        assertEquals(HttpStatus.NOT_FOUND, erreur.getStatusCode());
    }
}
