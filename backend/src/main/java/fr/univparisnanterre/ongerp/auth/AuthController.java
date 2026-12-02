package fr.univparisnanterre.ongerp.auth;

import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("!demo")
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final CompteService comptes;
    private final JdbcTemplate jdbc;

    public AuthController(CompteService comptes, JdbcTemplate jdbc) {
        this.comptes = comptes;
        this.jdbc = jdbc;
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken(), "headerName", token.getHeaderName());
    }

    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal ComptePrincipal compte) {
        var org = jdbc.queryForMap("SELECT id, nom, slug FROM organisation WHERE id = ?", compte.organisationId());
        return Map.of("utilisateur", comptes.trouver(compte.id()), "organisation", org);
    }
}
