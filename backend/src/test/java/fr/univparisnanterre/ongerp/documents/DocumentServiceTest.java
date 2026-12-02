package fr.univparisnanterre.ongerp.documents;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class DocumentServiceTest {
    @Test
    void gardeSeulementLeNomDuFichier() {
        assertEquals("rapport.pdf", DocumentService.nomValide("../dossier/rapport.pdf"));
        assertEquals("rapport.PDF", DocumentService.nomValide("C:\\dossier\\rapport.PDF"));
    }

    @Test
    void refuseFormatsEtNomsInvalides() {
        for (String nom : new String[]{"script.html", "programme.exe", ".pdf", "rapport\n.txt", "sans-extension"}) {
            assertThrows(ResponseStatusException.class, () -> DocumentService.nomValide(nom));
        }
    }
}
