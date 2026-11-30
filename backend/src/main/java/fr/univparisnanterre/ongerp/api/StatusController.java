package fr.univparisnanterre.ongerp.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/status")
public class StatusController {

    @GetMapping
    public StatusResponse status() {
        return new StatusResponse("ONG-ERP", "UP", "0.2.0");
    }

    public record StatusResponse(String application, String status, String version) {}
}
