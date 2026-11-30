package fr.univparisnanterre.ongerp.reporting;

import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ReportingController {
    private final ReportingService reporting;

    public ReportingController(ReportingService reporting) {
        this.reporting = reporting;
    }

    @GetMapping("/dashboard")
    public TableauBordDto dashboard() {
        return reporting.tableauBord();
    }

    @GetMapping("/rapports/projets")
    public List<RapportProjetDto> rapports() {
        return reporting.rapports();
    }

    @GetMapping("/rapports/projets/{id}")
    public RapportProjetDto rapport(@PathVariable long id) {
        return reporting.rapport(id);
    }

    @GetMapping("/rapports/projets/export")
    public ResponseEntity<String> exporter() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "text/csv; charset=UTF-8")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=rapports-projets.csv")
                .body(ExportCsv.projets(reporting.rapports()));
    }
}
