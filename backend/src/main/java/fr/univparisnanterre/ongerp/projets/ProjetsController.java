package fr.univparisnanterre.ongerp.projets;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ProjetsController {
    private final ProjetService projets;
    private final MissionService missions;
    private final BesoinService besoins;

    public ProjetsController(ProjetService projets, MissionService missions, BesoinService besoins) {
        this.projets = projets;
        this.missions = missions;
        this.besoins = besoins;
    }

    @GetMapping("/projets")
    public List<ProjetDto> projets() { return projets.lister(); }

    @PostMapping("/projets")
    public ResponseEntity<ProjetDto> ajouterProjet(@Valid @RequestBody ProjetForm form) {
        return ResponseEntity.status(201).body(projets.ajouter(form));
    }

    @GetMapping("/projets/{id}")
    public ProjetDto projet(@PathVariable long id) { return projets.trouver(id); }

    @PutMapping("/projets/{id}")
    public ProjetDto modifierProjet(@PathVariable long id, @Valid @RequestBody ProjetForm form) {
        return projets.modifier(id, form);
    }

    @GetMapping("/projets/{id}/missions")
    public List<MissionDto> missions(@PathVariable long id) { return missions.lister(id); }

    @PostMapping("/projets/{id}/missions")
    public ResponseEntity<MissionDto> ajouterMission(@PathVariable long id, @Valid @RequestBody MissionForm form) {
        return ResponseEntity.status(201).body(missions.ajouter(id, form));
    }

    @GetMapping("/missions")
    public List<MissionDto> toutesMissions() { return missions.listerToutes(); }

    @GetMapping("/missions/{id}")
    public MissionDto mission(@PathVariable long id) { return missions.trouver(id); }

    @PutMapping("/missions/{id}")
    public MissionDto modifierMission(@PathVariable long id, @Valid @RequestBody MissionForm form) {
        return missions.modifier(id, form);
    }

    @GetMapping("/missions/{id}/besoins")
    public List<BesoinDto> besoins(@PathVariable long id) { return besoins.lister(id); }

    @PostMapping("/missions/{id}/besoins")
    public ResponseEntity<BesoinDto> ajouterBesoin(@PathVariable long id, @Valid @RequestBody BesoinForm form) {
        return ResponseEntity.status(201).body(besoins.ajouter(id, form));
    }

    @PutMapping("/missions/{id}/besoins/{besoinId}")
    public BesoinDto modifierBesoin(@PathVariable long id, @PathVariable long besoinId,
                                   @Valid @RequestBody EffectifForm form) {
        return besoins.modifier(id, besoinId, form);
    }

    @DeleteMapping("/missions/{id}/besoins/{besoinId}")
    public ResponseEntity<Void> supprimerBesoin(@PathVariable long id, @PathVariable long besoinId) {
        besoins.supprimer(id, besoinId);
        return ResponseEntity.noContent().build();
    }
}
