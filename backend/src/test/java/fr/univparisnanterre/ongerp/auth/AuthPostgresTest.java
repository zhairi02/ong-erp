package fr.univparisnanterre.ongerp.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockMultipartFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@EnabledIfEnvironmentVariable(named = "ONG_TEST_DB_URL", matches = ".+")
@SpringBootTest(properties = {
        "spring.datasource.url=${ONG_TEST_DB_URL}",
        "spring.datasource.username=${ONG_TEST_DB_USER:ong_erp}",
        "spring.datasource.password=${ONG_TEST_DB_PASSWORD:}"
})
@AutoConfigureMockMvc
@ActiveProfiles("auth-test")
@Transactional
class AuthPostgresTest {
    private static final String PASSWORD = "mot-de-passe-test-2026";
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;
    @Autowired PasswordEncoder encoder;
    private String slug;
    private long org;
    private long admin;
    private long financier;
    private long projetExterne;
    private long utilisateurExterne;

    @BeforeEach
    void preparer() {
        slug = "test-" + UUID.randomUUID();
        org = organisation(slug);
        admin = compte(org, "admin@test.org", "ADMIN");
        financier = compte(org, "finance@test.org", "FINANCIER");
        long autre = organisation("autre-" + UUID.randomUUID());
        utilisateurExterne = compte(autre, "admin@test.org", "ADMIN");
        projetExterne = jdbc.queryForObject("INSERT INTO projet(organisation_id,titre) VALUES (?,'Externe') RETURNING id", Long.class, autre);
    }

    private long organisation(String slug) {
        return jdbc.queryForObject("INSERT INTO organisation(nom,slug) VALUES ('ONG test',?) RETURNING id", Long.class, slug);
    }

    private long compte(long org, String email, String role) {
        long id = jdbc.queryForObject("""
                INSERT INTO utilisateur(organisation_id,email,nom_affiche,password_hash)
                VALUES (?,?,'Compte test',?) RETURNING id
                """, Long.class, org, email, encoder.encode(PASSWORD));
        jdbc.update("INSERT INTO utilisateur_role(organisation_id,utilisateur_id,role_code) VALUES (?,?,?)", org, id, role);
        return id;
    }

    private record Jeton(MockHttpSession session, String entete, String valeur) {}

    private Jeton csrf(MockHttpSession session) throws Exception {
        var req = get("/api/v1/auth/csrf");
        if (session != null) req.session(session);
        var resultat = mvc.perform(req).andExpect(status().isOk()).andReturn();
        JsonNode corps = json.readTree(resultat.getResponse().getContentAsString());
        return new Jeton((MockHttpSession) resultat.getRequest().getSession(false),
                corps.get("headerName").asText(), corps.get("token").asText());
    }

    private MockHttpSession connexion(String email) throws Exception {
        Jeton jeton = csrf(null);
        var resultat = mvc.perform(post("/api/v1/auth/login").session(jeton.session())
                        .header(jeton.entete(), jeton.valeur()).contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", slug + ":" + email).param("password", PASSWORD))
                .andExpect(status().isNoContent()).andReturn();
        return (MockHttpSession) resultat.getRequest().getSession(false);
    }

    @Test
    void connexionSessionEtDeconnexion() throws Exception {
        mvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
        MockHttpSession session = connexion("ADMIN@test.org");
        mvc.perform(get("/api/v1/auth/me").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.utilisateur.id").value(admin))
                .andExpect(jsonPath("$.utilisateur.roles[0]").value("ADMIN"))
                .andExpect(jsonPath("$.organisation.id").value(org))
                .andExpect(jsonPath("$.utilisateur.password_hash").doesNotExist());
        Jeton jeton = csrf(session);
        mvc.perform(post("/api/v1/auth/logout").session(session).header(jeton.entete(), jeton.valeur()))
                .andExpect(status().isNoContent());
        assertTrue(session.isInvalid());
    }

    @Test
    void refuseMauvaisMotDePasseEtRequeteSansCsrf() throws Exception {
        Jeton jeton = csrf(null);
        mvc.perform(post("/api/v1/auth/login").session(jeton.session())
                        .param("username", slug + ":admin@test.org").param("password", "incorrect"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/auth/login").session(jeton.session()).header(jeton.entete(), jeton.valeur())
                        .param("username", slug + ":admin@test.org").param("password", "incorrect"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void financierNePeutPasGererLesComptesNiCreerUnProjet() throws Exception {
        MockHttpSession session = connexion("finance@test.org");
        mvc.perform(get("/api/v1/dashboard").session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/utilisateurs").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/benevoles").session(session)).andExpect(status().isForbidden());
        Jeton jeton = csrf(session);
        mvc.perform(post("/api/v1/projets").session(session).header(jeton.entete(), jeton.valeur())
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void isolationEntreOrganisations() throws Exception {
        MockHttpSession session = connexion("admin@test.org");
        mvc.perform(get("/api/v1/projets/" + projetExterne).session(session)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/utilisateurs/" + utilisateurExterne).session(session)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/utilisateurs").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void creationCompteEtInvalidationApresDesactivation() throws Exception {
        MockHttpSession adminSession = connexion("admin@test.org");
        Jeton jeton = csrf(adminSession);
        var resultat = mvc.perform(post("/api/v1/utilisateurs").session(adminSession)
                .header(jeton.entete(), jeton.valeur()).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"Coordinateur","email":"Coord@test.org","actif":true,
                         "roles":["COORDINATEUR"],"motDePasse":"mot-de-passe-test-2026"}
                        """))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.email").value("coord@test.org"))
                .andReturn();
        long id = json.readTree(resultat.getResponse().getContentAsString()).get("id").asLong();
        String hash = jdbc.queryForObject("SELECT password_hash FROM utilisateur WHERE id = ?", String.class, id);
        assertNotEquals(PASSWORD, hash);
        assertTrue(encoder.matches(PASSWORD, hash));
        MockHttpSession financeSession = connexion("finance@test.org");
        mvc.perform(put("/api/v1/utilisateurs/" + financier).session(adminSession)
                        .header(jeton.entete(), jeton.valeur()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Financier","email":"finance@test.org","actif":false,"roles":["FINANCIER"]}
                                """))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/auth/me").session(financeSession)).andExpect(status().isUnauthorized());
        assertTrue(financeSession.isInvalid());
    }

    @Test
    void dernierAdministrateurProtege() throws Exception {
        MockHttpSession session = connexion("admin@test.org");
        Jeton jeton = csrf(session);
        mvc.perform(put("/api/v1/utilisateurs/" + admin).session(session)
                        .header(jeton.entete(), jeton.valeur()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Admin","email":"admin@test.org","actif":false,"roles":["ADMIN"]}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void documentsProtegesEtTelechargeables() throws Exception {
        long projet = jdbc.queryForObject("INSERT INTO projet(organisation_id,titre) VALUES (?,'Projet test') RETURNING id", Long.class, org);
        MockHttpSession session = connexion("admin@test.org");
        Jeton jeton = csrf(session);
        byte[] contenu = "Compte rendu".getBytes(StandardCharsets.UTF_8);
        var fichier = new MockMultipartFile("fichier", "rapport.txt", "text/plain", contenu);
        String url = "/api/v1/projets/" + projet + "/documents";
        var resultat = mvc.perform(multipart(url).file(fichier).session(session).header(jeton.entete(), jeton.valeur()))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.nom").value("rapport.txt")).andReturn();
        long id = json.readTree(resultat.getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(get(url).session(session)).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(get("/api/v1/documents/" + id + "/telecharger").session(session))
                .andExpect(status().isOk()).andExpect(content().bytes(contenu));
        mvc.perform(get("/api/v1/projets/" + projetExterne + "/documents").session(session)).andExpect(status().isNotFound());
        var fichierInterdit = new MockMultipartFile("fichier", "script.html", "text/html", contenu);
        mvc.perform(multipart(url).file(fichierInterdit).session(session).header(jeton.entete(), jeton.valeur()))
                .andExpect(status().isBadRequest());
        MockHttpSession financeSession = connexion("finance@test.org");
        Jeton financeJeton = csrf(financeSession);
        mvc.perform(get(url).session(financeSession)).andExpect(status().isOk());
        mvc.perform(delete("/api/v1/documents/" + id).session(financeSession).header(financeJeton.entete(), financeJeton.valeur()))
                .andExpect(status().isForbidden());
        long documentExterne = jdbc.queryForObject("""
                INSERT INTO document_projet(organisation_id,projet_id,nom_original,chemin_stockage,taille_octets,contenu)
                SELECT organisation_id,id,'externe.txt','db:externe',0,decode('','hex') FROM projet WHERE id=? RETURNING id
                """, Long.class, projetExterne);
        mvc.perform(get("/api/v1/documents/" + documentExterne + "/telecharger").session(session)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/v1/documents/" + id).session(session).header(jeton.entete(), jeton.valeur()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/documents/" + id + "/telecharger").session(session)).andExpect(status().isNotFound());
    }

    @Test
    void espacePersonnelLimiteAuProfilLie() throws Exception {
        long utilisateur = compte(org, "volontaire@test.org", "BENEVOLE");
        long profil = jdbc.queryForObject("INSERT INTO benevole(organisation_id,nom) VALUES (?,'Volontaire') RETURNING id", Long.class, org);
        long autre = jdbc.queryForObject("INSERT INTO benevole(organisation_id,nom) VALUES (?,'Autre volontaire') RETURNING id", Long.class, org);
        long autreDispo = jdbc.queryForObject("""
                INSERT INTO disponibilite(organisation_id,benevole_id,debut,fin) VALUES (?,?,now(),now()+interval '1 hour') RETURNING id
                """, Long.class, org, autre);
        MockHttpSession session = connexion("volontaire@test.org");
        mvc.perform(get("/api/v1/espace-benevole/profil").session(session)).andExpect(status().isNotFound());
        MockHttpSession adminSession = connexion("admin@test.org");
        Jeton adminJeton = csrf(adminSession);
        mvc.perform(put("/api/v1/utilisateurs/" + utilisateur + "/benevole").session(adminSession)
                .header(adminJeton.entete(), adminJeton.valeur()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"benevoleId\":" + profil + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.benevoleId").value(profil));
        mvc.perform(get("/api/v1/espace-benevole/profil").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(profil));
        mvc.perform(get("/api/v1/benevoles/" + autre).session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/espace-benevole/missions").session(session)).andExpect(status().isOk());
        Jeton jeton = csrf(session);
        mvc.perform(post("/api/v1/espace-benevole/disponibilites").session(session).header(jeton.entete(), jeton.valeur())
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"debut":"2030-07-12T08:00:00+02:00","fin":"2030-07-12T12:00:00+02:00"}
                        """))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/v1/espace-benevole/disponibilites").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(delete("/api/v1/espace-benevole/disponibilites/" + autreDispo).session(session).header(jeton.entete(), jeton.valeur()))
                .andExpect(status().isNotFound());
    }

    @Test
    void jeuDeDonneesCoherentEtNonDuplique() throws Exception {
        String sql = new ClassPathResource("demo/donnees.sql").getContentAsString(StandardCharsets.UTF_8)
                .replace("'ong-demo'", "'" + slug + "'");
        jdbc.execute(sql);
        jdbc.execute(sql);
        assertEquals(5L, jdbc.queryForObject("SELECT count(*) FROM projet WHERE organisation_id=?", Long.class, org));
        assertEquals(12L, jdbc.queryForObject("SELECT count(*) FROM mission WHERE organisation_id=?", Long.class, org));
        assertEquals(16L, jdbc.queryForObject("SELECT count(*) FROM benevole WHERE organisation_id=?", Long.class, org));
        assertEquals(21L, jdbc.queryForObject("SELECT count(*) FROM affectation WHERE organisation_id=?", Long.class, org));
        assertEquals(4L, jdbc.queryForObject("SELECT count(*) FROM document_projet WHERE organisation_id=? AND contenu IS NOT NULL", Long.class, org));
        assertEquals(0L, jdbc.queryForObject("""
                SELECT count(*) FROM affectation a JOIN mission m ON m.id=a.mission_id AND m.organisation_id=a.organisation_id
                WHERE a.organisation_id=? AND (NOT EXISTS (SELECT 1 FROM competence_benevole c WHERE c.organisation_id=a.organisation_id
                    AND c.benevole_id=a.benevole_id AND c.competence=a.competence_affectee)
                    OR NOT EXISTS (SELECT 1 FROM disponibilite d WHERE d.organisation_id=a.organisation_id AND d.benevole_id=a.benevole_id
                    AND d.debut<=m.debut AND d.fin>=m.fin))
                """, Long.class, org));
    }

}
