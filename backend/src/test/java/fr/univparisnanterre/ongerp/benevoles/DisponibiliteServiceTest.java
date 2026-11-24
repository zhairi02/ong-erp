package fr.univparisnanterre.ongerp.benevoles;

import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DisponibiliteServiceTest {

    @Test
    void refuseDeuxDisponibilitesQuiSeChevauchent() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        OrganisationCourante organisation = mock(OrganisationCourante.class);
        BenevoleService benevoles = mock(BenevoleService.class);
        when(organisation.id()).thenReturn(1L);
        when(benevoles.trouver(1)).thenReturn(
                new BenevoleDto(1L, "Sarah", "sarah@example.org", true, List.of()));
        OffsetDateTime debut = OffsetDateTime.parse("2030-06-20T09:00:00+02:00");
        OffsetDateTime fin = OffsetDateTime.parse("2030-06-20T13:00:00+02:00");
        when(jdbc.queryForObject(anyString(), eq(Integer.class), eq(1L), eq(1L),
                eq(fin), eq(debut))).thenReturn(1);

        DisponibiliteService service = new DisponibiliteService(jdbc, organisation, benevoles);
        ResponseStatusException erreur = assertThrows(ResponseStatusException.class,
                () -> service.ajouter(1, new DisponibiliteForm(debut, fin)));
        assertEquals(HttpStatus.CONFLICT, erreur.getStatusCode());
    }

    @Test
    void laFinDoitEtreApresLeDebut() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        OrganisationCourante organisation = mock(OrganisationCourante.class);
        BenevoleService benevoles = mock(BenevoleService.class);
        when(benevoles.trouver(1)).thenReturn(
                new BenevoleDto(1L, "Sarah", "sarah@example.org", true, List.of()));

        DisponibiliteService service = new DisponibiliteService(jdbc, organisation, benevoles);
        OffsetDateTime debut = OffsetDateTime.parse("2030-06-20T14:00:00+02:00");
        OffsetDateTime fin = OffsetDateTime.parse("2030-06-20T10:00:00+02:00");

        ResponseStatusException erreur = assertThrows(ResponseStatusException.class,
                () -> service.ajouter(1, new DisponibiliteForm(debut, fin)));
        assertEquals(HttpStatus.BAD_REQUEST, erreur.getStatusCode());
    }
}
