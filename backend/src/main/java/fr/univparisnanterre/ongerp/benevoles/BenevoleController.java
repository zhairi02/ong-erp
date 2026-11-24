package fr.univparisnanterre.ongerp.benevoles;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/benevoles")
public class BenevoleController {

    private final BenevoleService benevoles;
    private final DisponibiliteService disponibilites;

    public BenevoleController(BenevoleService benevoles, DisponibiliteService disponibilites) {
        this.benevoles = benevoles;
        this.disponibilites = disponibilites;
    }

    @GetMapping
    public List<BenevoleDto> lister() {
        return benevoles.lister();
    }

    @GetMapping("/{id}")
    public BenevoleDto trouver(@PathVariable long id) {
        return benevoles.trouver(id);
    }

    @PostMapping
    public ResponseEntity<BenevoleDto> ajouter(@Valid @RequestBody BenevoleForm form) {
        BenevoleDto resultat = benevoles.ajouter(form);
        return ResponseEntity.created(URI.create("/api/v1/benevoles/" + resultat.id())).body(resultat);
    }

    @PutMapping("/{id}")
    public BenevoleDto modifier(@PathVariable long id, @Valid @RequestBody BenevoleForm form) {
        return benevoles.modifier(id, form);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactiver(@PathVariable long id) {
        benevoles.desactiver(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/disponibilites")
    public List<DisponibiliteDto> disponibilites(@PathVariable long id) {
        return disponibilites.lister(id);
    }

    @PostMapping("/{id}/disponibilites")
    public ResponseEntity<DisponibiliteDto> ajouterDisponibilite(
            @PathVariable long id, @Valid @RequestBody DisponibiliteForm form) {
        DisponibiliteDto resultat = disponibilites.ajouter(id, form);
        return ResponseEntity.created(URI.create("/api/v1/benevoles/" + id
                + "/disponibilites/" + resultat.id())).body(resultat);
    }

    @DeleteMapping("/{id}/disponibilites/{disponibiliteId}")
    public ResponseEntity<Void> supprimerDisponibilite(@PathVariable long id,
                                                        @PathVariable long disponibiliteId) {
        disponibilites.supprimer(id, disponibiliteId);
        return ResponseEntity.noContent().build();
    }
}
