package fr.univparisnanterre.ongerp.finances;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Lance uniquement si une base PostgreSQL de test est fournie (voir doc/finances.md).
@EnabledIfEnvironmentVariable(named = "ONG_TEST_DB_URL", matches = ".+")
@SpringBootTest(properties = {
        "spring.datasource.url=${ONG_TEST_DB_URL}",
        "spring.datasource.username=${ONG_TEST_DB_USER:ong_erp}",
        "spring.datasource.password=${ONG_TEST_DB_PASSWORD:}"
})
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@Transactional
class FinancesPostgresTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ObjectMapper json;

    private long projetId;
    private long projetAutreOng;
    private long donateurAutreOng;

    @DynamicPropertySource
    static void motDePasseDeTest(DynamicPropertyRegistry registry) {
        registry.add("ong.demo.password", () -> UUID.randomUUID().toString());
    }

    @BeforeEach
    void creerProjets() {
        projetId = jdbc.queryForObject("""
                INSERT INTO projet (organisation_id, titre, budget_previsionnel)
                SELECT id, 'Projet test finances', 20000 FROM organisation WHERE slug = 'ong-demo'
                RETURNING id
                """, Long.class);
        Long autreOng = jdbc.queryForObject("""
                INSERT INTO organisation (nom, slug) VALUES ('Autre ONG', 'autre-ong-test')
                ON CONFLICT (slug) DO UPDATE SET nom = EXCLUDED.nom RETURNING id
                """, Long.class);
        projetAutreOng = jdbc.queryForObject("""
                INSERT INTO projet (organisation_id, titre) VALUES (?, 'Projet externe') RETURNING id
                """, Long.class, autreOng);
        donateurAutreOng = jdbc.queryForObject("""
                INSERT INTO donateur (organisation_id, nom) VALUES (?, 'Donateur externe') RETURNING id
                """, Long.class, autreOng);
    }

    @Test
    void calculeLeBilanDepuisLesOperationsEnregistrees() throws Exception {
        long donateurId = creer("/api/v1/donateurs", """
                {"nom":"Fondation Solidaire","email":"Contact@Fondation.test","organisation":"Fondation"}
                """).get("id").asLong();
        creer("/api/v1/dons", """
                {"projetId":%d,"donateurId":%d,"montant":1500,"recuLe":"2026-11-02","reference":"VIR-1"}
                """.formatted(projetId, donateurId));
        creer("/api/v1/dons", """
                {"projetId":%d,"montant":500.00,"recuLe":"2026-11-05"}
                """.formatted(projetId));
        long depenseId = creer("/api/v1/depenses", """
                {"projetId":%d,"libelle":"Location camion","montant":350,"depenseeLe":"2026-11-06"}
                """.formatted(projetId)).get("id").asLong();

        mvc.perform(authentifie(get("/api/v1/projets/" + projetId + "/finances")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.budgetPrevisionnel").value(20000.00))
                .andExpect(jsonPath("$.totalDons").value(2000.00))
                .andExpect(jsonPath("$.totalDepenses").value(350.00))
                .andExpect(jsonPath("$.soldeDonsMoinsDepenses").value(1650.00))
                .andExpect(jsonPath("$.budgetMoinsDepenses").value(19650.00));

        mvc.perform(authentifie(get("/api/v1/projets/" + projetId + "/dons")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].donateurId").value(donateurId));
        mvc.perform(authentifie(get("/api/v1/depenses/" + depenseId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.libelle").value("Location camion"));
        mvc.perform(authentifie(get("/api/v1/donateurs/" + donateurId)))
                .andExpect(jsonPath("$.email").value("contact@fondation.test"));
    }

    @Test
    void unProjetSansOperationAUnBilanAZero() throws Exception {
        mvc.perform(authentifie(get("/api/v1/projets/" + projetId + "/finances")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDons").value(0))
                .andExpect(jsonPath("$.soldeDonsMoinsDepenses").value(0));
    }

    @Test
    void refuseLesDonneesDUneAutreOrganisation() throws Exception {
        mvc.perform(authentifie(post("/api/v1/dons")).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"projetId":%d,"montant":100,"recuLe":"2026-11-02"}
                                """.formatted(projetAutreOng)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erreur").value("Projet introuvable"));
        mvc.perform(authentifie(post("/api/v1/dons")).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"projetId":%d,"donateurId":%d,"montant":100,"recuLe":"2026-11-02"}
                                """.formatted(projetId, donateurAutreOng)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erreur").value("Donateur introuvable"));
        mvc.perform(authentifie(get("/api/v1/projets/" + projetAutreOng + "/finances")))
                .andExpect(status().isNotFound());

        Integer dons = jdbc.queryForObject("SELECT COUNT(*) FROM don WHERE projet_id IN (?, ?)",
                Integer.class, projetId, projetAutreOng);
        assertEquals(0, dons);
    }

    @Test
    void refuseUnMontantNulOuNegatif() throws Exception {
        for (String montant : new String[] {"0", "-20"}) {
            mvc.perform(authentifie(post("/api/v1/depenses")).contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"projetId":%d,"libelle":"Essence","montant":%s,"depenseeLe":"2026-11-02"}
                                    """.formatted(projetId, montant)))
                    .andExpect(status().isBadRequest());
        }
    }

    private JsonNode creer(String url, String corps) throws Exception {
        String reponse = mvc.perform(authentifie(post(url))
                        .contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(reponse);
    }

    private MockHttpServletRequestBuilder authentifie(MockHttpServletRequestBuilder requete) {
        return requete.with(user("coordinateur"));
    }
}
