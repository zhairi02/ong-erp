package fr.univparisnanterre.ongerp.projets;

import fr.univparisnanterre.ongerp.benevoles.OrganisationCourante;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BesoinService {
    private final JdbcTemplate jdbc;
    private final OrganisationCourante organisation;
    private final MissionService missions;

    public BesoinService(JdbcTemplate jdbc, OrganisationCourante organisation, MissionService missions) {
        this.jdbc = jdbc;
        this.organisation = organisation;
        this.missions = missions;
    }

    public List<BesoinDto> lister(long missionId) {
        long org = organisation.id();
        missions.trouver(org, missionId, false);
        return jdbc.query("SELECT * FROM besoin_mission WHERE organisation_id = ? AND mission_id = ? ORDER BY id",
                this::versDto, org, missionId);
    }

    @Transactional
    public BesoinDto ajouter(long missionId, BesoinForm form) {
        verifierEffectif(form.effectifRequis());
        if (form.competence() == null || form.competence().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Competence obligatoire");
        }
        String competence = form.competence().trim().toLowerCase(Locale.ROOT);
        long org = organisation.id();
        missions.trouver(org, missionId, true);
        int nombre = jdbc.queryForObject("""
                SELECT COUNT(*) FROM besoin_mission WHERE organisation_id = ? AND mission_id = ?
                AND LOWER(competence) = ?
                """, Integer.class, org, missionId, competence);
        if (nombre > 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Competence deja demandee");
        long id = jdbc.queryForObject("""
                INSERT INTO besoin_mission (organisation_id, mission_id, competence, effectif_requis)
                VALUES (?, ?, ?, ?) RETURNING id
                """, Long.class, org, missionId, competence, form.effectifRequis());
        return new BesoinDto(id, missionId, competence, form.effectifRequis());
    }

    @Transactional
    public BesoinDto modifier(long missionId, long id, EffectifForm form) {
        verifierEffectif(form.effectifRequis());
        long org = organisation.id();
        missions.trouver(org, missionId, true);
        var besoin = trouver(org, missionId, id);
        if (confirmes(org, besoin) > form.effectifRequis()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Effectif inferieur aux affectations confirmees");
        }
        jdbc.update("""
                UPDATE besoin_mission SET effectif_requis = ?
                WHERE organisation_id = ? AND mission_id = ? AND id = ?
                """, form.effectifRequis(), org, missionId, id);
        return new BesoinDto(id, missionId, besoin.competence(), form.effectifRequis());
    }

    @Transactional
    public void supprimer(long missionId, long id) {
        long org = organisation.id();
        missions.trouver(org, missionId, true);
        var besoin = trouver(org, missionId, id);
        if (confirmes(org, besoin) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Des affectations sont encore confirmees");
        }
        jdbc.update("DELETE FROM besoin_mission WHERE organisation_id = ? AND mission_id = ? AND id = ?",
                org, missionId, id);
    }

    private BesoinDto trouver(long org, long missionId, long id) {
        var besoins = jdbc.query("SELECT * FROM besoin_mission WHERE organisation_id = ? AND mission_id = ? AND id = ?",
                this::versDto, org, missionId, id);
        if (besoins.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Besoin introuvable");
        return besoins.getFirst();
    }

    private int confirmes(long org, BesoinDto besoin) {
        return jdbc.queryForObject("""
                SELECT COUNT(*) FROM affectation WHERE organisation_id = ? AND mission_id = ?
                AND statut = 'CONFIRMEE' AND LOWER(competence_affectee) = LOWER(?)
                """, Integer.class, org, besoin.missionId(), besoin.competence());
    }

    private void verifierEffectif(Integer effectif) {
        if (effectif == null || effectif <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Effectif strictement positif obligatoire");
        }
    }

    private BesoinDto versDto(ResultSet rs, int n) throws SQLException {
        return new BesoinDto(rs.getLong("id"), rs.getLong("mission_id"), rs.getString("competence"),
                rs.getInt("effectif_requis"));
    }
}
