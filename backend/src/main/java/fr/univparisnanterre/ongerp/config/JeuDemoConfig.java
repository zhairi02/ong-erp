package fr.univparisnanterre.ongerp.config;

import fr.univparisnanterre.ongerp.auth.CompteService;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
@Profile("local & !demo")
@ConditionalOnProperty(name = "ong.seed-demo", havingValue = "true")
public class JeuDemoConfig {
    @Bean
    @Order(20)
    ApplicationRunner peupler(JdbcTemplate jdbc, TransactionTemplate transaction, PasswordEncoder encoder,
            @Value("${SEED_USER_PASSWORD:}") String password) {
        return args -> {
            String sql = new ClassPathResource("demo/donnees.sql").getContentAsString(StandardCharsets.UTF_8);
            transaction.executeWithoutResult(status -> {
                jdbc.execute(sql);
                if (password.isBlank()) return;
                long org = jdbc.queryForObject("SELECT id FROM organisation WHERE slug = 'ong-demo' FOR UPDATE", Long.class);
                if (Boolean.TRUE.equals(jdbc.queryForObject("SELECT comptes_installes FROM jeu_demo_installe WHERE organisation_id = ?", Boolean.class, org))) return;
                String hash = encoder.encode(CompteService.verifierMotDePasse(password));
                creerCompte(jdbc, org, "projets@ong.test", "Responsable des projets", "CHEF_PROJET", hash);
                creerCompte(jdbc, org, "finances@ong.test", "Responsable financier", "FINANCIER", hash);
                creerCompte(jdbc, org, "coordination@ong.test", "Coordination des bénévoles", "COORDINATEUR", hash);
                var profils = jdbc.queryForList("SELECT id FROM benevole WHERE organisation_id = ? AND email = 'camille.demo@ong.test' AND utilisateur_id IS NULL", Long.class, org);
                if (!profils.isEmpty()) {
                    Long compte = creerCompte(jdbc, org, "camille.demo@ong.test", "Camille Laurent", "BENEVOLE", hash);
                    if (compte != null) jdbc.update("UPDATE benevole SET utilisateur_id = ? WHERE organisation_id = ? AND id = ?", compte, org, profils.getFirst());
                }
                jdbc.update("UPDATE jeu_demo_installe SET comptes_installes = TRUE WHERE organisation_id = ?", org);
            });
        };
    }

    private Long creerCompte(JdbcTemplate jdbc, long org, String email, String nom, String role, String hash) {
        // On ne change pas les comptes deja presents, ni leurs mots de passe.
        var ids = jdbc.queryForList("""
                INSERT INTO utilisateur(organisation_id,email,nom_affiche,password_hash)
                VALUES(?,?,?,?) ON CONFLICT DO NOTHING RETURNING id
                """, Long.class, org, email, nom, hash);
        if (ids.isEmpty()) return null;
        long id = ids.getFirst();
        jdbc.update("INSERT INTO utilisateur_role(organisation_id,utilisateur_id,role_code) VALUES(?,?,?)", org, id, role);
        return id;
    }
}
