package fr.univparisnanterre.ongerp.config;

import fr.univparisnanterre.ongerp.auth.CompteService;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
@Profile("local & !demo")
public class LocalDataConfig {
    @Bean
    @Order(10)
    ApplicationRunner initialiserAdmin(JdbcTemplate jdbc, PasswordEncoder encoder, TransactionTemplate transaction,
            @Value("${ADMIN_EMAIL:admin@ong.test}") String email,
            @Value("${ADMIN_PASSWORD:}") String password) {
        return args -> transaction.executeWithoutResult(status -> {
            jdbc.update("INSERT INTO organisation(nom, slug) VALUES ('Solidarités Horizon', 'ong-demo') ON CONFLICT (slug) DO NOTHING");
            long org = jdbc.queryForObject("SELECT id FROM organisation WHERE slug = 'ong-demo' FOR UPDATE", Long.class);
            Long nombre = jdbc.queryForObject("SELECT count(*) FROM utilisateur WHERE organisation_id = ?", Long.class, org);
            // Le compte n'est cree qu'au premier lancement, sans reinitialiser le mot de passe.
            if (nombre > 0) return;
            if (email.isBlank() || !email.contains("@") || email.length() > 255) {
                throw new IllegalStateException("ADMIN_EMAIL invalide");
            }
            String hash = encoder.encode(CompteService.verifierMotDePasse(password));
            long id = jdbc.queryForObject("""
                    INSERT INTO utilisateur(organisation_id, email, nom_affiche, password_hash)
                    VALUES (?, ?, 'Administrateur', ?) RETURNING id
                    """, Long.class, org, email.trim().toLowerCase(Locale.ROOT), hash);
            jdbc.update("INSERT INTO utilisateur_role(organisation_id, utilisateur_id, role_code) VALUES (?, ?, 'ADMIN')", org, id);
        });
    }
}
