package fr.univparisnanterre.ongerp.finances;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/projets/{projetId}")
public class ProjetFinancesController {

    private final DonService dons;
    private final DepenseService depenses;
    private final BilanService bilans;

    public ProjetFinancesController(DonService dons, DepenseService depenses, BilanService bilans) {
        this.dons = dons;
        this.depenses = depenses;
        this.bilans = bilans;
    }

    @GetMapping("/dons")
    public List<DonDto> dons(@PathVariable long projetId) {
        return dons.listerParProjet(projetId);
    }

    @GetMapping("/depenses")
    public List<DepenseDto> depenses(@PathVariable long projetId) {
        return depenses.listerParProjet(projetId);
    }

    @GetMapping("/finances")
    public BilanFinancierDto finances(@PathVariable long projetId) {
        return bilans.bilan(projetId);
    }
}
