package fr.univparisnanterre.ongerp.projets;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjetsServiceTest {
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final OrganisationCourante org = mock(OrganisationCourante.class);
    private final ProjetService projets = new ProjetService(jdbc, org);
    private final MissionService missions = new MissionService(jdbc, org, projets);
    private final BesoinService besoins = new BesoinService(jdbc, org, missions);

    @Test
    void budgetNegatifRefuse() {
        var erreur = assertThrows(ResponseStatusException.class, () -> projets.ajouter(
                new ProjetForm("Projet", null, BigDecimal.valueOf(-1), null, null, null, null)));
        assertEquals(HttpStatus.BAD_REQUEST, erreur.getStatusCode());
        verifyNoInteractions(jdbc);
    }

    @Test
    void datesInverseesRefusees() {
        var jour = LocalDate.of(2026, 12, 10);
        var erreur = assertThrows(ResponseStatusException.class, () -> projets.ajouter(
                new ProjetForm("Projet", null, BigDecimal.ZERO, 0, jour, jour.minusDays(1), null)));
        assertEquals(HttpStatus.BAD_REQUEST, erreur.getStatusCode());
        verifyNoInteractions(jdbc);
    }

    @Test
    void horairesIdentiquesRefuses() {
        var debut = OffsetDateTime.parse("2026-12-10T09:00:00+01:00");
        var erreur = assertThrows(ResponseStatusException.class, () -> missions.ajouter(1,
                new MissionForm("Mission", null, debut, debut, null, null)));
        assertEquals(HttpStatus.BAD_REQUEST, erreur.getStatusCode());
        verifyNoInteractions(jdbc);
    }

    @Test
    void effectifNonPositifRefuse() {
        for (int nombre : new int[] {0, -1}) {
            var erreur = assertThrows(ResponseStatusException.class, () -> besoins.ajouter(1,
                    new BesoinForm("logistique", nombre)));
            assertEquals(HttpStatus.BAD_REQUEST, erreur.getStatusCode());
        }
        verifyNoInteractions(jdbc);
    }
}
