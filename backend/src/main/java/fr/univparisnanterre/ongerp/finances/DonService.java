package fr.univparisnanterre.ongerp.finances;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DonService {

    private final JdbcTemplate jdbc;
    private final OrganisationCourante organisation;
    private final ProjetVerification projets;
    private final DonateurService donateurs;

    public DonService(JdbcTemplate jdbc, OrganisationCourante organisation,
                      ProjetVerification projets, DonateurService donateurs) {
        this.jdbc = jdbc;
        this.organisation = organisation;
        this.projets = projets;
        this.donateurs = donateurs;
    }

    public List<DonDto> lister() {
        return jdbc.query("""
                SELECT id, projet_id, donateur_id, montant, recu_le, reference FROM don
                WHERE organisation_id = ? ORDER BY recu_le DESC, id DESC
                """, this::versDto, organisation.id());
    }

    public List<DonDto> listerParProjet(long projetId) {
        long orgId = organisation.id();
        projets.verifierExiste(orgId, projetId);
        return jdbc.query("""
                SELECT id, projet_id, donateur_id, montant, recu_le, reference FROM don
                WHERE organisation_id = ? AND projet_id = ? ORDER BY recu_le DESC, id DESC
                """, this::versDto, orgId, projetId);
    }

    @Transactional
    public DonDto enregistrer(DonForm form) {
        BigDecimal montant = Montants.verifier(form.montant());
        long orgId = organisation.id();
        projets.verifierExiste(orgId, form.projetId());
        if (form.donateurId() != null) {
            donateurs.trouver(form.donateurId());
        }
        String reference = form.reference() == null || form.reference().isBlank()
                ? null : form.reference().trim();

        Long id = jdbc.queryForObject("""
                INSERT INTO don (organisation_id, projet_id, donateur_id, montant, recu_le, reference)
                VALUES (?, ?, ?, ?, ?, ?) RETURNING id
                """, Long.class, orgId, form.projetId(), form.donateurId(), montant,
                form.recuLe(), reference);
        return new DonDto(id, form.projetId(), form.donateurId(), montant, form.recuLe(), reference);
    }

    private DonDto versDto(ResultSet rs, int n) throws SQLException {
        return new DonDto(rs.getLong("id"), rs.getLong("projet_id"),
                rs.getObject("donateur_id", Long.class), rs.getBigDecimal("montant"),
                rs.getObject("recu_le", LocalDate.class), rs.getString("reference"));
    }
}
