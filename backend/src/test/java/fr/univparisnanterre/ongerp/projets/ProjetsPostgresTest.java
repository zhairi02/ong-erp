package fr.univparisnanterre.ongerp.projets;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@EnabledIfEnvironmentVariable(named = "ONG_TEST_DB_URL", matches = ".+")
@SpringBootTest(properties = {
        "spring.datasource.url=${ONG_TEST_DB_URL}",
        "spring.datasource.username=${ONG_TEST_DB_USER:ong_erp}",
        "spring.datasource.password=${ONG_TEST_DB_PASSWORD:}"
})
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@Transactional
class ProjetsPostgresTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;
    private static final String P = "/api/v1/projets";
    private static final String M = "/api/v1/missions/";
    private static final String PROJET = """
            {"titre":"Distribution alimentaire","budgetPrevisionnel":20000,"objectifFamilles":50,
            "dateDebut":"2026-12-01","dateFin":"2026-12-31"}
            """;
    private static final String MISSION = """
            {"titre":"Preparation des colis","debut":"2026-12-10T09:00:00+01:00",
            "fin":"2026-12-10T12:00:00+01:00","lieu":"Entrepot"}
            """;

    @DynamicPropertySource
    static void motDePasse(DynamicPropertyRegistry registry) {
        registry.add("ong.demo.password", () -> UUID.randomUUID().toString());
    }

    @Test
    void creerEtModifierProjet() throws Exception {
        long id = creer(P, PROJET);
        mvc.perform(get(P + "/" + id).with(user("coordinateur")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.budgetPrevisionnel").value(20000))
                .andExpect(jsonPath("$.statut").value("BROUILLON"));
        mvc.perform(get(P).with(user("coordinateur"))).andExpect(status().isOk());
        envoyer(put(P + "/" + id), PROJET.replace("\"titre\":", "\"statut\":\"EN_COURS\",\"titre\":"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("EN_COURS"));
    }

    @Test
    void refuseProjetInvalide() throws Exception {
        for (String corps : new String[] {PROJET.replace("20000", "-1"),
                PROJET.replace("2026-12-31", "2026-11-30"),
                PROJET.replace("50", "-1"), PROJET.replace("Distribution alimentaire", " "),
                PROJET.replace("\"titre\":", "\"statut\":\"INCONNU\",\"titre\":")}) {
            envoyer(post(P), corps).andExpect(status().isBadRequest());
        }
    }

    @Test
    void creerMissionEtBesoin() throws Exception {
        long projet = creer(P, PROJET);
        long mission = creer(P + "/" + projet + "/missions", MISSION);
        String besoins = M + mission + "/besoins";
        long besoin = creer(besoins, "{\"competence\":\" Logistique \",\"effectifRequis\":2}");
        mvc.perform(get(P + "/" + projet + "/missions").with(user("coordinateur")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(mission));
        mvc.perform(get(besoins).with(user("coordinateur"))).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].competence").value("logistique"));
        envoyer(put(besoins + "/" + besoin), "{\"effectifRequis\":3}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.effectifRequis").value(3));
        mvc.perform(delete(besoins + "/" + besoin).with(user("coordinateur")))
                .andExpect(status().isNoContent());
    }

    @Test
    void refuseMissionInvalideOuSansProjet() throws Exception {
        long projet = creer(P, PROJET);
        envoyer(post(P + "/" + projet + "/missions"), MISSION.replace("12:00:00", "08:00:00"))
                .andExpect(status().isBadRequest());
        envoyer(post(P + "/-1/missions"), MISSION).andExpect(status().isNotFound());
    }

    @Test
    void refuseBesoinsInvalidesOuEnDouble() throws Exception {
        long mission = creer(P + "/" + creer(P, PROJET) + "/missions", MISSION);
        String url = M + mission + "/besoins";
        creer(url, "{\"competence\":\"logistique\",\"effectifRequis\":2}");
        envoyer(post(url), "{\"competence\":\" LOGISTIQUE \",\"effectifRequis\":2}")
                .andExpect(status().isConflict());
        for (int nombre : new int[] {0, -1}) {
            envoyer(post(url), "{\"competence\":\"conduite\",\"effectifRequis\":" + nombre + "}")
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void integrationFinancesEtAffectations() throws Exception {
        long projet = creer(P, PROJET);
        long mission = creer(P + "/" + projet + "/missions", MISSION);
        String besoins = M + mission + "/besoins";
        long besoin = creer(besoins, "{\"competence\":\"logistique\",\"effectifRequis\":2}");
        creer("/api/v1/dons", "{\"projetId\":" + projet + ",\"montant\":100,\"recuLe\":\"2026-12-01\"}");
        for (String nom : new String[] {"Benevole A", "Benevole B"}) {
            long benevole = creer("/api/v1/benevoles", "{\"nom\":\"" + nom + "\",\"competences\":[\"logistique\"]}");
            creer("/api/v1/benevoles/" + benevole + "/disponibilites", """
                    {"debut":"2026-12-10T08:00:00+01:00","fin":"2026-12-10T13:00:00+01:00"}
                    """);
            creer(M + mission + "/affectations", "{\"benevoleId\":" + benevole + ",\"competence\":\"logistique\"}");
        }
        envoyer(put(besoins + "/" + besoin), "{\"effectifRequis\":1}").andExpect(status().isConflict());
        mvc.perform(delete(besoins + "/" + besoin).with(user("coordinateur"))).andExpect(status().isConflict());
        envoyer(put(M + mission), MISSION.replace("12:00:00", "13:00:00")).andExpect(status().isConflict());
        mvc.perform(get(P + "/" + projet + "/dons").with(user("coordinateur")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].montant").value(100));
    }

    @Test
    void isoleLesOrganisationsEtExigeAuthentification() throws Exception {
        long org = jdbc.queryForObject("INSERT INTO organisation(nom,slug) VALUES ('Autre ONG',?) RETURNING id",
                Long.class, UUID.randomUUID().toString());
        long projet = jdbc.queryForObject("INSERT INTO projet(organisation_id,titre) VALUES (?, 'Autre projet') RETURNING id",
                Long.class, org);
        long mission = jdbc.queryForObject("""
                INSERT INTO mission(organisation_id,projet_id,titre,debut,fin)
                VALUES (?,?,'Autre mission',now(),now()+interval '1 hour') RETURNING id
                """, Long.class, org, projet);
        mvc.perform(get(P)).andExpect(status().isUnauthorized());
        mvc.perform(get(P + "/" + projet).with(user("coordinateur"))).andExpect(status().isNotFound());
        envoyer(put(P + "/" + projet), PROJET).andExpect(status().isNotFound());
        envoyer(post(P + "/" + projet + "/missions"), MISSION).andExpect(status().isNotFound());
        mvc.perform(get(M + mission + "/besoins").with(user("coordinateur"))).andExpect(status().isNotFound());
        envoyer(put(M + mission), MISSION).andExpect(status().isNotFound());
    }

    private ResultActions envoyer(MockHttpServletRequestBuilder req, String corps) throws Exception {
        return mvc.perform(req.with(user("coordinateur")).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private long creer(String url, String corps) throws Exception {
        return json.readTree(envoyer(post(url), corps).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("id").asLong();
    }
}
