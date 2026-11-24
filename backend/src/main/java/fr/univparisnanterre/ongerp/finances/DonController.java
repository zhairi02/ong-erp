package fr.univparisnanterre.ongerp.finances;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dons")
public class DonController {

    private final DonService dons;

    public DonController(DonService dons) {
        this.dons = dons;
    }

    @GetMapping
    public List<DonDto> lister() {
        return dons.lister();
    }

    @PostMapping
    public ResponseEntity<DonDto> enregistrer(@Valid @RequestBody DonForm form) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dons.enregistrer(form));
    }
}
