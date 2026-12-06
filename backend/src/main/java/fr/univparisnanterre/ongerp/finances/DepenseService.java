package fr.univparisnanterre.ongerp.finances;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DepenseService {

    private final JdbcTemplate jdbc;
    private final OrganisationCourante organisation;
    private final ProjetVerification projets;

    public DepenseService(JdbcTemplate jdbc, OrganisationCourante organisation,
                          ProjetVerification projets) {
        this.jdbc = jdbc;
        this.organisation = organisation;
        this.projets = projets;
    }

    public List<DepenseDto> lister() {
        return jdbc.query("""
                SELECT id, projet_id, libelle, montant, depensee_le FROM depense
                WHERE organisation_id = ? ORDER BY depensee_le DESC, id DESC
                """, this::versDto, organisation.id());
    }

    public DepenseDto trouver(long id) {
        var resultats = jdbc.query("""
                SELECT id, projet_id, libelle, montant, depensee_le FROM depense
                WHERE organisation_id = ? AND id = ?
                """, this::versDto, organisation.id(), id);
        if (resultats.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Depense introuvable");
        }
        return resultats.get(0);
    }

    public List<DepenseDto> listerParProjet(long projetId) {
        long orgId = organisation.id();
        projets.verifierExiste(orgId, projetId);
        return jdbc.query("""
                SELECT id, projet_id, libelle, montant, depensee_le FROM depense
                WHERE organisation_id = ? AND projet_id = ? ORDER BY depensee_le DESC, id DESC
                """, this::versDto, orgId, projetId);
    }

    public DepenseDto enregistrer(DepenseForm form) {
        BigDecimal montant = Montants.verifier(form.montant());
        long orgId = organisation.id();
        projets.verifierExiste(orgId, form.projetId());

        Long id = jdbc.queryForObject("""
                INSERT INTO depense (organisation_id, projet_id, libelle, montant, depensee_le)
                VALUES (?, ?, ?, ?, ?) RETURNING id
                """, Long.class, orgId, form.projetId(), form.libelle().trim(), montant,
                form.depenseeLe());
        return new DepenseDto(id, form.projetId(), form.libelle().trim(), montant, form.depenseeLe());
    }

    private DepenseDto versDto(ResultSet rs, int n) throws SQLException {
        return new DepenseDto(rs.getLong("id"), rs.getLong("projet_id"), rs.getString("libelle"),
                rs.getBigDecimal("montant"), rs.getObject("depensee_le", LocalDate.class));
    }
}
