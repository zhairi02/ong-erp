package fr.univparisnanterre.ongerp.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@Profile("demo")
public class DemoDataConfig {

    @Bean
    ApplicationRunner creerOrganisationDemo(JdbcTemplate jdbc) {
        return args -> jdbc.update("""
                INSERT INTO organisation (nom, slug) VALUES ('ONG Demo', 'ong-demo')
                ON CONFLICT (slug) DO NOTHING
                """);
    }
}
