package fr.univparisnanterre.ongerp.auth;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class CompteServiceTest {
    @Test
    void motDePasseValide() {
        assertEquals("un-mot-de-passe", CompteService.verifierMotDePasse("un-mot-de-passe"));
    }

    @Test
    void motDePasseTropCourtOuTropLong() {
        assertThrows(ResponseStatusException.class, () -> CompteService.verifierMotDePasse("1234"));
        assertThrows(ResponseStatusException.class, () -> CompteService.verifierMotDePasse(null));
        assertThrows(ResponseStatusException.class, () -> CompteService.verifierMotDePasse("é".repeat(37)));
    }
}
