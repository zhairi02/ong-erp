package fr.univparisnanterre.ongerp.auth;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!demo")
@RequestMapping("/api/v1/utilisateurs")
public class CompteController {
    private final CompteService comptes;

    public CompteController(CompteService comptes) { this.comptes = comptes; }

    @GetMapping
    public List<CompteDto> lister() { return comptes.lister(); }

    @GetMapping("/{id}")
    public CompteDto trouver(@PathVariable long id) { return comptes.trouver(id); }

    @PostMapping
    public ResponseEntity<CompteDto> ajouter(@Valid @RequestBody CompteForm form) {
        return ResponseEntity.status(201).body(comptes.ajouter(form));
    }

    @PutMapping("/{id}")
    public CompteDto modifier(@PathVariable long id, @Valid @RequestBody CompteForm form) {
        return comptes.modifier(id, form);
    }
}
