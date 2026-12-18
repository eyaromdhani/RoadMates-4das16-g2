package tn.esprit.autoloc.avis.exception;

import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> handleFeign(FeignException e) {
        boolean notFound = e.status() == 404;
        HttpStatus status = notFound ? HttpStatus.NOT_FOUND : HttpStatus.SERVICE_UNAVAILABLE;

        String target = e.request() != null
                ? e.request().httpMethod() + " " + e.request().url()
                : "inconnu";
        String upstreamStatus = e.status() > 0 ? String.valueOf(e.status()) : "aucune réponse";

        log.error("Appel inter-MS en échec : {} -> statut reçu : {} -> {}",
                target, upstreamStatus, e.getMessage());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", notFound
                ? "Ressource introuvable dans un autre microservice"
                : "Un microservice requis est indisponible ou a renvoyé une erreur");
        body.put("appel", target);
        body.put("statutRecu", upstreamStatus);
        body.put("detail", e.getMessage());
        return ResponseEntity.status(status).body(body);
    }
}