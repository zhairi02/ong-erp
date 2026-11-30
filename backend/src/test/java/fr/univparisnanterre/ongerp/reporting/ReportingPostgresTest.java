package fr.univparisnanterre.ongerp.reporting;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
class ReportingPostgresTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired OrganisationCourante organisation;
    @Autowired ReportingService reporting;

    @DynamicPropertySource
    static void motDePasse(DynamicPropertyRegistry registry) {
        registry.add("ong.demo.password", () -> UUID.randomUUID().toString());
    }

    @Test
    void bilanAvecDonsDepensesEtBesoins() throws Exception {
        long org = organisation.id();
        var avant = reporting.tableauBord();
        long projet = jdbc.queryForObject("""
                INSERT INTO projet(organisation_id,titre,budget_previsionnel,statut)
                VALUES (?, 'Distribution test', 20000, 'EN_COURS') RETURNING id
                """, Long.class, org);
        for (int montant : new int[]{1500, 500}) {
            jdbc.update("INSERT INTO don(organisation_id,projet_id,montant,recu_le) VALUES (?,?,?,CURRENT_DATE)", org, projet, montant);
        }
        for (int montant : new int[]{300, 50}) {
            jdbc.update("INSERT INTO depense(organisation_id,projet_id,libelle,montant,depensee_le) VALUES (?,?,'Transport',?,CURRENT_DATE)", org, projet, montant);
        }
        long mission = mission(org, projet, "PLANIFIEE");
        long annulee = mission(org, projet, "ANNULEE");
        long terminee = mission(org, projet, "TERMINEE");
        jdbc.update("INSERT INTO besoin_mission(organisation_id,mission_id,competence,effectif_requis) VALUES (?,?,'logistique',3), (?,?,'conduite',2), (?,?,'logistique',8), (?,?,'logistique',9)", org, mission, org, mission, org, annulee, org, terminee);
        long benevole = jdbc.queryForObject("INSERT INTO benevole(organisation_id,nom) VALUES (?,'Benevole test') RETURNING id", Long.class, org);
        long autre = jdbc.queryForObject("INSERT INTO benevole(organisation_id,nom,actif) VALUES (?,'Inactif',false) RETURNING id", Long.class, org);
        jdbc.update("INSERT INTO disponibilite(organisation_id,benevole_id,debut,fin) VALUES (?,?,now()-interval '1 hour',now()+interval '1 hour'), (?,?,now()-interval '1 hour',now()+interval '1 hour')", org, benevole, org, autre);
        jdbc.update("INSERT INTO affectation(organisation_id,mission_id,benevole_id,competence_affectee,statut) VALUES (?,?,?,'logistique','CONFIRMEE'), (?,?,?,'conduite','ANNULEE'), (?,?,?,'logistique','CONFIRMEE')", org, mission, benevole, org, mission, autre, org, annulee, benevole);

        mvc.perform(get("/api/v1/rapports/projets/" + projet).with(user("coordinateur")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalDons").value(2000))
                .andExpect(jsonPath("$.totalDepenses").value(350)).andExpect(jsonPath("$.solde").value(1650))
                .andExpect(jsonPath("$.budgetRestant").value(19650)).andExpect(jsonPath("$.missions").value(3))
                .andExpect(jsonPath("$.missionsAVenir").value(1)).andExpect(jsonPath("$.missionsTerminees").value(1))
                .andExpect(jsonPath("$.affectationsConfirmees").value(1)).andExpect(jsonPath("$.placesRestantes").value(4));
        mvc.perform(get("/api/v1/dashboard").with(user("coordinateur")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.projets").value(avant.projets() + 1))
                .andExpect(jsonPath("$.benevolesActifs").value(avant.benevolesActifs() + 1))
                .andExpect(jsonPath("$.benevolesDisponibles").value(avant.benevolesDisponibles() + 1))
                .andExpect(jsonPath("$.placesRestantes").value(avant.placesRestantes() + 4));
        mvc.perform(get("/api/v1/rapports/projets/export").with(user("coordinateur")))
                .andExpect(status().isOk()).andExpect(header().string("Content-Type", containsString("text/csv")))
                .andExpect(content().string(containsString("Distribution test")));
    }

    @Test
    void projetExterneEtAccesAnonyme() throws Exception {
        long org = jdbc.queryForObject("INSERT INTO organisation(nom,slug) VALUES ('Autre ONG',?) RETURNING id", Long.class, UUID.randomUUID().toString());
        long projet = jdbc.queryForObject("INSERT INTO projet(organisation_id,titre) VALUES (?,'Projet externe reporting') RETURNING id", Long.class, org);
        mvc.perform(get("/api/v1/dashboard")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/rapports/projets/export")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/rapports/projets/" + projet).with(user("coordinateur"))).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/rapports/projets").with(user("coordinateur")))
                .andExpect(status().isOk()).andExpect(content().string(not(containsString("Projet externe reporting"))));
    }

    private long mission(long org, long projet, String statut) {
        return jdbc.queryForObject("""
                INSERT INTO mission(organisation_id,projet_id,titre,debut,fin,statut)
                VALUES (?,?,'Mission test',now()+interval '1 day',now()+interval '2 days',?) RETURNING id
                """, Long.class, org, projet, statut);
    }
}
