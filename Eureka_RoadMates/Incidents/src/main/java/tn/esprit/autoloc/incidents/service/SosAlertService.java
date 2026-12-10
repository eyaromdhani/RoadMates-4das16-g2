package tn.esprit.autoloc.incidents.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.autoloc.incidents.entity.SosAlert;
import tn.esprit.autoloc.incidents.entity.SosStatus;
import tn.esprit.autoloc.incidents.repository.SosAlertRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SosAlertService {

    private final SosAlertRepository repository;

    public SosAlertService(SosAlertRepository repository) {
        this.repository = repository;
    }

    // CREATE
    public SosAlert create(SosAlert alert) {
        alert.setId(null);
        alert.setStatus(SosStatus.ACTIVE);              // une alerte démarre toujours active
        alert.setResolvedAt(null);
        alert.setCreatedAt(LocalDateTime.now());
        alert.setUpdatedAt(LocalDateTime.now());
        return repository.save(alert);
    }

    // READ (liste, filtres facultatifs)
    public List<SosAlert> findAll(SosStatus status, Long userId) {
        if (status != null && userId != null) return repository.findByUserIdAndStatus(userId, status);
        if (status != null) return repository.findByStatus(status);
        if (userId != null) return repository.findByUserId(userId);
        return repository.findAll();
    }

    // READ (une seule)
    public SosAlert findById(String id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Alerte SOS introuvable : " + id));
    }

    // UPDATE : l'utilisateur (userId) n'est pas modifiable
    public SosAlert update(String id, SosAlert data) {
        SosAlert existing = findById(id);
        existing.setTripId(data.getTripId());
        existing.setLatitude(data.getLatitude());
        existing.setLongitude(data.getLongitude());
        existing.setMessage(data.getMessage());
        if (data.getStatus() != null) {
            existing.setStatus(data.getStatus());
            if (data.getStatus() == SosStatus.RESOLVED || data.getStatus() == SosStatus.FALSE_ALARM) {
                existing.setResolvedAt(LocalDateTime.now());    // date de clôture
            } else {
                existing.setResolvedAt(null);
            }
        }
        existing.setUpdatedAt(LocalDateTime.now());
        return repository.save(existing);
    }

    // DELETE
    public void delete(String id) {
        findById(id);
        repository.deleteById(id);
    }
}