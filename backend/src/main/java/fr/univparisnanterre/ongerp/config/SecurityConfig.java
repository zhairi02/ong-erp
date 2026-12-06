package fr.univparisnanterre.ongerp.config;

import fr.univparisnanterre.ongerp.auth.ComptesConnexion;
import fr.univparisnanterre.ongerp.auth.SessionFiltre;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextHolderFilter;

@Configuration
@Profile("!demo")
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, ComptesConnexion comptes) throws Exception {
        return http
                .addFilterAfter(new SessionFiltre(comptes), SecurityContextHolderFilter.class)
                .httpBasic(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .formLogin(form -> form.loginPage("/api/v1/auth/login").loginProcessingUrl("/api/v1/auth/login")
                        .successHandler((req, res, auth) -> res.setStatus(204))
                        .failureHandler((req, res, erreur) -> erreur(res, 401, "Identifiants invalides")))
                .logout(logout -> logout.logoutUrl("/api/v1/auth/logout")
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler((req, res, auth) -> res.setStatus(204)))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) -> erreur(res, 401, "Connexion requise"))
                        .accessDeniedHandler((req, res, e) -> erreur(res, 403, "Acces refuse ou jeton CSRF invalide")))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/status", "/api/v1/auth/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/auth/me").authenticated()
                        .requestMatchers("/api/v1/utilisateurs", "/api/v1/utilisateurs/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/espace-benevole/**").hasRole("BENEVOLE")
                        .requestMatchers(HttpMethod.GET, "/api/v1/projets/*/documents", "/api/v1/documents/*/telecharger")
                                .hasAnyRole("ADMIN", "CHEF_PROJET", "FINANCIER", "COORDINATEUR")
                        .requestMatchers("/api/v1/projets/*/documents", "/api/v1/documents/*")
                                .hasAnyRole("ADMIN", "CHEF_PROJET")
                        .requestMatchers("/api/v1/donateurs", "/api/v1/donateurs/**", "/api/v1/dons",
                                "/api/v1/depenses", "/api/v1/depenses/**", "/api/v1/projets/*/dons",
                                "/api/v1/projets/*/depenses", "/api/v1/projets/*/finances",
                                "/api/v1/dashboard", "/api/v1/rapports/projets", "/api/v1/rapports/projets/**")
                                .hasAnyRole("ADMIN", "FINANCIER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/benevoles", "/api/v1/benevoles/**",
                                "/api/v1/missions/*/affectations", "/api/v1/missions/*/affectations/**")
                                .hasAnyRole("ADMIN", "CHEF_PROJET", "COORDINATEUR")
                        .requestMatchers("/api/v1/benevoles", "/api/v1/benevoles/**",
                                "/api/v1/missions/*/affectations", "/api/v1/missions/*/affectations/**")
                                .hasAnyRole("ADMIN", "COORDINATEUR")
                        .requestMatchers(HttpMethod.GET, "/api/v1/projets", "/api/v1/projets/*", "/api/v1/missions",
                                "/api/v1/projets/*/missions", "/api/v1/missions/*", "/api/v1/missions/*/besoins")
                                .hasAnyRole("ADMIN", "CHEF_PROJET", "COORDINATEUR", "FINANCIER")
                        .requestMatchers("/api/v1/projets", "/api/v1/projets/*", "/api/v1/projets/*/missions",
                                "/api/v1/missions/*", "/api/v1/missions/*/besoins", "/api/v1/missions/*/besoins/*")
                                .hasAnyRole("ADMIN", "CHEF_PROJET")
                        .anyRequest().denyAll())
                .build();
    }

    private void erreur(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"erreur\":\"" + message + "\"}");
    }
}
