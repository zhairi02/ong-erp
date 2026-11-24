package fr.univparisnanterre.ongerp.finances;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/donateurs")
public class DonateurController {

    private final DonateurService donateurs;

    public DonateurController(DonateurService donateurs) {
        this.donateurs = donateurs;
    }

    @GetMapping
    public List<DonateurDto> lister() {
        return donateurs.lister();
    }

    @GetMapping("/{id}")
    public DonateurDto trouver(@PathVariable long id) {
        return donateurs.trouver(id);
    }

    @PostMapping
    public ResponseEntity<DonateurDto> ajouter(@Valid @RequestBody DonateurForm form) {
        DonateurDto resultat = donateurs.ajouter(form);
        return ResponseEntity.created(URI.create("/api/v1/donateurs/" + resultat.id())).body(resultat);
    }

    @PutMapping("/{id}")
    public DonateurDto modifier(@PathVariable long id, @Valid @RequestBody DonateurForm form) {
        return donateurs.modifier(id, form);
    }
}
