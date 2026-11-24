package fr.univparisnanterre.ongerp.benevoles;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BenevoleServiceTest {

    @Test
    void refuseDeuxBenevolesAvecLeMemeEmail() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        OrganisationCourante organisation = mock(OrganisationCourante.class);
        when(organisation.id()).thenReturn(1L);
        when(jdbc.queryForObject(anyString(), eq(Integer.class), eq(1L),
                eq("sarah@example.org"), eq(-1L))).thenReturn(1);

        BenevoleService service = new BenevoleService(jdbc, organisation);
        BenevoleForm form = new BenevoleForm("Sarah Martin", "Sarah@Example.org", true,
                List.of("logistique"));

        ResponseStatusException erreur = assertThrows(ResponseStatusException.class,
                () -> service.ajouter(form));
        assertEquals(HttpStatus.CONFLICT, erreur.getStatusCode());
    }

    @Test
    void refuseUnBenevoleInexistant() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        OrganisationCourante organisation = mock(OrganisationCourante.class);
        when(organisation.id()).thenReturn(1L);

        BenevoleService service = new BenevoleService(jdbc, organisation);
        ResponseStatusException erreur = assertThrows(ResponseStatusException.class,
                () -> service.trouver(999));
        assertEquals(HttpStatus.NOT_FOUND, erreur.getStatusCode());
    }
}
