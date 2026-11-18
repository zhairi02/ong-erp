package fr.univparisnanterre.ongerp.benevoles;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/missions/{missionId}/affectations")
public class AffectationController {

    private final AffectationService affectations;

    public AffectationController(AffectationService affectations) {
        this.affectations = affectations;
    }

    @GetMapping
    public List<AffectationDto> lister(@PathVariable long missionId) {
        return affectations.lister(missionId);
    }

    @PostMapping
    public ResponseEntity<AffectationDto> affecter(@PathVariable long missionId,
                                                   @Valid @RequestBody AffectationForm form) {
        return ResponseEntity.status(201).body(affectations.affecter(missionId, form));
    }

    @DeleteMapping("/{benevoleId}")
    public ResponseEntity<Void> annuler(@PathVariable long missionId, @PathVariable long benevoleId) {
        affectations.annuler(missionId, benevoleId);
        return ResponseEntity.noContent().build();
    }
}
