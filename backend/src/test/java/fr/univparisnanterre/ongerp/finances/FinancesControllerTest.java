package fr.univparisnanterre.ongerp.finances;

import fr.univparisnanterre.ongerp.config.DemoSecurityConfig;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {DonateurController.class, DonController.class,
        DepenseController.class, ProjetFinancesController.class})
@Import(DemoSecurityConfig.class)
@ActiveProfiles("demo")
class FinancesControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private DonateurService donateurs;

    @MockitoBean
    private DonService dons;

    @MockitoBean
    private DepenseService depenses;

    @MockitoBean
    private BilanService bilans;

    @DynamicPropertySource
    static void motDePasseDeTest(DynamicPropertyRegistry registry) {
        registry.add("ong.demo.password", () -> UUID.randomUUID().toString());
    }

    @Test
    void refuseUnAppelSansAuthentification() throws Exception {
        mvc.perform(get("/api/v1/projets/1/finances"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(bilans);
    }

    @Test
    void creeUnDon() throws Exception {
        when(dons.enregistrer(any())).thenReturn(new DonDto(1L, 7L, null,
                new BigDecimal("2000.00"), LocalDate.of(2026, 11, 20), "VIR-1"));

        mvc.perform(post("/api/v1/dons").with(user("coordinateur"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"projetId":7,"montant":2000,"recuLe":"2026-11-20","reference":"VIR-1"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.montant").value(2000.00))
                .andExpect(jsonPath("$.recuLe").value("2026-11-20"));
    }

    @Test
    void refuseUnDonSansMontant() throws Exception {
        mvc.perform(post("/api/v1/dons").with(user("coordinateur"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projetId\":7,\"recuLe\":\"2026-11-20\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("Champs manquants ou invalides"));
        verifyNoInteractions(dons);
    }

    @Test
    void refuseUneDateMalFormee() throws Exception {
        mvc.perform(post("/api/v1/depenses").with(user("coordinateur"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projetId\":7,\"libelle\":\"Essence\",\"montant\":10,\"depenseeLe\":\"hier\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(depenses);
    }

    @Test
    void transmetLeRefusDUnMontantNegatif() throws Exception {
        when(dons.enregistrer(any())).thenThrow(
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le montant doit etre positif"));

        mvc.perform(post("/api/v1/dons").with(user("coordinateur"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projetId\":7,\"montant\":-5,\"recuLe\":\"2026-11-20\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("Le montant doit etre positif"));
    }

    @Test
    void retourneLeBilanDuProjet() throws Exception {
        when(bilans.bilan(7)).thenReturn(BilanFinancierDto.calculer(7L, new BigDecimal("20000.00"),
                new BigDecimal("2000.00"), new BigDecimal("350.00")));

        mvc.perform(get("/api/v1/projets/7/finances").with(user("coordinateur")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.budgetPrevisionnel").value(20000.00))
                .andExpect(jsonPath("$.totalDons").value(2000.00))
                .andExpect(jsonPath("$.totalDepenses").value(350.00))
                .andExpect(jsonPath("$.soldeDonsMoinsDepenses").value(1650.00))
                .andExpect(jsonPath("$.budgetMoinsDepenses").value(19650.00));
    }

    @Test
    void repondNotFoundPourUnProjetIntrouvable() throws Exception {
        when(bilans.bilan(99)).thenThrow(
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Projet introuvable"));

        mvc.perform(get("/api/v1/projets/99/finances").with(user("coordinateur")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erreur").value("Projet introuvable"));
    }

    @Test
    void laisseLesAutresRoutesProjetsBloquees() throws Exception {
        mvc.perform(get("/api/v1/projets/7").with(user("coordinateur")))
                .andExpect(status().isForbidden());
    }
}
