package fr.univparisnanterre.ongerp.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class SessionFiltre extends OncePerRequestFilter {
    private final ComptesConnexion comptes;

    public SessionFiltre(ComptesConnexion comptes) {
        this.comptes = comptes;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof ComptePrincipal compte
                && !comptes.sessionValide(compte)) {
            // Un compte modifie ou desactive doit se reconnecter.
            var session = request.getSession(false);
            if (session != null) session.invalidate();
            SecurityContextHolder.clearContext();
            response.setStatus(401);
            response.setContentType("application/json");
            response.getWriter().write("{\"erreur\":\"Session expiree\"}");
            return;
        }
        chain.doFilter(request, response);
    }
}
