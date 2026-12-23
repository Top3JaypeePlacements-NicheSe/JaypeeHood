package com.jaypeehood.backend.shared.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    public record HealthResponse(String kaam_kar_ra_hai) {}

    @GetMapping
    public HealthResponse health() {
        return new HealthResponse("up and running baby");
    }
}
