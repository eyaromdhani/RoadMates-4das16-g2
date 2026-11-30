package tn.esprit.autoloc.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
public class FallbackController {

    // @RequestMapping (et pas @GetMapping) : le fallback marche pour GET, POST, PUT, DELETE...
    @RequestMapping("/fallback/paiement")
    public Mono<ResponseEntity<Map<String, Object>>> paiementFallback() {
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "service", "paiement",
                "status", 503,
                "message", "Le service Paiement est momentanément indisponible. Veuillez réessayer plus tard.",
                "timestamp", LocalDateTime.now().toString()
        )));
    }
}