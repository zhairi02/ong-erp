package fr.univparisnanterre.ongerp.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatusControllerTest {

    @Test
    void doitRetournerLeStatutEtLaVersion() {
        StatusController.StatusResponse resultat = new StatusController().status();
        assertEquals("ONG-ERP", resultat.application());
        assertEquals("UP", resultat.status());
        assertEquals("1.0.0", resultat.version());
    }
}
