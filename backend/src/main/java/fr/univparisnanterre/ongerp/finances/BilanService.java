package fr.univparisnanterre.ongerp.finances;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BilanService {

    private final JdbcTemplate jdbc;
    private final OrganisationCourante organisation;

    public BilanService(JdbcTemplate jdbc, OrganisationCourante organisation) {
        this.jdbc = jdbc;
        this.organisation = organisation;
    }

    public BilanFinancierDto bilan(long projetId) {
        long orgId = organisation.id();
        var budgets = jdbc.queryForList(
                "SELECT budget_previsionnel FROM projet WHERE organisation_id = ? AND id = ?",
                BigDecimal.class, orgId, projetId);
        if (budgets.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Projet introuvable");
        }

        // Les totaux sont toujours recalcules a partir des dons et depenses enregistres.
        BigDecimal totalDons = jdbc.queryForObject("""
                SELECT COALESCE(SUM(montant), 0) FROM don
                WHERE organisation_id = ? AND projet_id = ?
                """, BigDecimal.class, orgId, projetId);
        BigDecimal totalDepenses = jdbc.queryForObject("""
                SELECT COALESCE(SUM(montant), 0) FROM depense
                WHERE organisation_id = ? AND projet_id = ?
                """, BigDecimal.class, orgId, projetId);

        return BilanFinancierDto.calculer(projetId, budgets.get(0), totalDons, totalDepenses);
    }
}
