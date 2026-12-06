package fr.univparisnanterre.ongerp.benevoles;

import fr.univparisnanterre.ongerp.auth.ComptePrincipal;
import jakarta.validation.Valid;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("!demo")
@RequestMapping("/api/v1/espace-benevole")
public class EspaceBenevoleController {
    private final JdbcTemplate jdbc;
    private final BenevoleService benevoles;
    private final DisponibiliteService disponibilites;

    public EspaceBenevoleController(JdbcTemplate jdbc, BenevoleService benevoles, DisponibiliteService disponibilites) {
        this.jdbc = jdbc;
        this.benevoles = benevoles;
        this.disponibilites = disponibilites;
    }

    private long profil(ComptePrincipal compte) {
        var ids = jdbc.queryForList("SELECT id FROM benevole WHERE organisation_id = ? AND utilisateur_id = ? AND actif",
                Long.class, compte.organisationId(), compte.id());
        if (ids.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucun profil benevole actif associe au compte");
        return ids.getFirst();
    }

    @GetMapping("/profil")
    public BenevoleDto profilConnecte(@AuthenticationPrincipal ComptePrincipal compte) {
        return benevoles.trouver(profil(compte));
    }

    @GetMapping("/disponibilites")
    public List<DisponibiliteDto> lister(@AuthenticationPrincipal ComptePrincipal compte) {
        return disponibilites.lister(profil(compte));
    }

    @PostMapping("/disponibilites")
    public ResponseEntity<DisponibiliteDto> ajouter(@AuthenticationPrincipal ComptePrincipal compte,
                                                   @Valid @RequestBody DisponibiliteForm form) {
        return ResponseEntity.status(201).body(disponibilites.ajouter(profil(compte), form));
    }

    @DeleteMapping("/disponibilites/{id}")
    public ResponseEntity<Void> supprimer(@AuthenticationPrincipal ComptePrincipal compte, @PathVariable long id) {
        disponibilites.supprimer(profil(compte), id);
        return ResponseEntity.noContent().build();
    }

    public record MissionPersonnelle(long affectationId, long missionId, String mission, String projet, String lieu,
                                      OffsetDateTime debut, OffsetDateTime fin, String competence,
                                      String statut, String statutMission) {}

    @GetMapping("/missions")
    public List<MissionPersonnelle> missions(@AuthenticationPrincipal ComptePrincipal compte) {
        return jdbc.query("""
                SELECT a.id, m.id AS mission_id, m.titre AS mission, p.titre AS projet, m.lieu,
                       m.debut, m.fin, a.competence_affectee, a.statut, m.statut AS statut_mission
                FROM affectation a JOIN mission m ON m.organisation_id = a.organisation_id AND m.id = a.mission_id
                JOIN projet p ON p.organisation_id = m.organisation_id AND p.id = m.projet_id
                WHERE a.organisation_id = ? AND a.benevole_id = ? ORDER BY m.debut DESC
                """, (rs, n) -> new MissionPersonnelle(rs.getLong("id"), rs.getLong("mission_id"), rs.getString("mission"),
                rs.getString("projet"), rs.getString("lieu"), rs.getObject("debut", OffsetDateTime.class),
                rs.getObject("fin", OffsetDateTime.class), rs.getString("competence_affectee"), rs.getString("statut"),
                rs.getString("statut_mission")), compte.organisationId(), profil(compte));
    }
}
