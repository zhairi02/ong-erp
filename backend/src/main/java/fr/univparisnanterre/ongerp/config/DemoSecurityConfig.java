package fr.univparisnanterre.ongerp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Profile("demo")
public class DemoSecurityConfig {

    @Bean
    SecurityFilterChain demoSecurity(HttpSecurity http) throws Exception {
        // Connexion locale simple, en attendant la gestion des comptes.
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/v1/status").permitAll()
                        .requestMatchers("/api/v1/benevoles", "/api/v1/benevoles/**").authenticated()
                        .requestMatchers("/api/v1/missions/*/affectations", "/api/v1/missions/*/affectations/**").authenticated()
                        .requestMatchers("/api/v1/donateurs", "/api/v1/donateurs/**").authenticated()
                        .requestMatchers("/api/v1/dons", "/api/v1/depenses", "/api/v1/depenses/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/projets/*/dons",
                                "/api/v1/projets/*/depenses", "/api/v1/projets/*/finances").authenticated()
                        .requestMatchers("/api/v1/projets", "/api/v1/projets/*",
                                "/api/v1/projets/*/missions", "/api/v1/missions/*",
                                "/api/v1/missions", "/api/v1/missions/*/besoins", "/api/v1/missions/*/besoins/*").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/dashboard", "/api/v1/rapports/projets",
                                "/api/v1/rapports/projets/*").authenticated()
                        .anyRequest().denyAll())
                .build();
    }

    @Bean
    PasswordEncoder demoPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService demoUsers(@Value("${ong.demo.user:coordinateur}") String username,
                                 @Value("${ong.demo.password:}") String password,
                                 PasswordEncoder encoder) {
        if (password.length() < 12) {
            throw new IllegalStateException("DEMO_PASSWORD doit contenir au moins 12 caracteres");
        }
        var utilisateur = User.withUsername(username)
                .password(encoder.encode(password))
                .roles("COORDINATEUR")
                .build();
        return new InMemoryUserDetailsManager(utilisateur);
    }
}
