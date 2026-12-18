package tn.esprit.autoloc.avis.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.autoloc.avis.client.ReservationClient;
import tn.esprit.autoloc.avis.client.dto.BookingDto;
import tn.esprit.autoloc.avis.client.dto.RideIndexDto;
import tn.esprit.autoloc.avis.entity.ReviewRight;
import tn.esprit.autoloc.avis.entity.RightStatus;
import tn.esprit.autoloc.avis.repository.ReviewRightRepository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewRightService {

    private final ReviewRightRepository reviewRightRepository;
    private final ReservationClient reservationClient;

    @Value("${reviews.booking.completed-status:TERMINEE}")
    private String completedStatus;

    @Value("${reviews.right.expiration-days:7}")
    private int expirationDays;

    // CREATE
    public ReviewRight create(ReviewRight right) {
        reviewRightRepository
                .findByRideIdAndReviewerIdAndRevieweeId(right.getRideId(), right.getReviewerId(), right.getRevieweeId())
                .ifPresent(r -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Un droit existe déjà pour ce trajet, ce reviewer et ce reviewee");
                });

        right.setId(null);
        right.setStatus(RightStatus.PENDING);
        right.setCreatedAt(new Date());
        if (right.getExpiresAt() == null) {
            right.setExpiresAt(expirationDate());
        }
        return reviewRightRepository.save(right);
    }

    // F1 : création des droits à partir d'une réservation (appel MS Réservation)
    public List<ReviewRight> createFromBooking(String bookingId) {
        BookingDto booking = reservationClient.getBooking(bookingId);

        if (!completedStatus.equalsIgnoreCase(booking.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La réservation n'est pas terminée (statut actuel : " + booking.getStatus() + ")");
        }

        String driverId = booking.getDriverId();
        String passengerId = booking.getPassengerId();

        // Si la réservation ne contient pas le conducteur, on le cherche dans l'index des trajets
        if (driverId == null && booking.getRideId() != null) {
            RideIndexDto ride = reservationClient.getRide(booking.getRideId());
            driverId = ride.getDriverId();
        }

        if (driverId == null || passengerId == null || booking.getRideId() == null) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Conducteur, passager ou trajet introuvable dans la réservation");
        }

        List<ReviewRight> created = new ArrayList<>();
        addIfMissing(created, booking, passengerId, driverId); // passager -> conducteur
        addIfMissing(created, booking, driverId, passengerId); // conducteur -> passager

        if (created.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Les droits d'avis existent déjà pour cette réservation");
        }
        return created;
    }

    private void addIfMissing(List<ReviewRight> created, BookingDto booking, String reviewerId, String revieweeId) {
        boolean exists = reviewRightRepository
                .findByRideIdAndReviewerIdAndRevieweeId(booking.getRideId(), reviewerId, revieweeId)
                .isPresent();
        if (exists) return;

        ReviewRight right = new ReviewRight();
        right.setBookingId(booking.getId());
        right.setRideId(booking.getRideId());
        right.setReviewerId(reviewerId);
        right.setRevieweeId(revieweeId);
        right.setStatus(RightStatus.PENDING);
        right.setCreatedAt(new Date());
        right.setExpiresAt(expirationDate());
        created.add(reviewRightRepository.save(right));
    }

    private Date expirationDate() {
        return new Date(System.currentTimeMillis() + expirationDays * 24L * 60 * 60 * 1000);
    }

    // READ
    public List<ReviewRight> getAll() {
        return reviewRightRepository.findAll();
    }

    public ReviewRight getById(String id) {
        return reviewRightRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "ReviewRight introuvable : " + id));
    }

    public List<ReviewRight> getByReviewer(String reviewerId) {
        return reviewRightRepository.findByReviewerId(reviewerId);
    }

    public List<ReviewRight> getByStatus(RightStatus status) {
        return reviewRightRepository.findByStatus(status);
    }

    // UPDATE
    public ReviewRight update(String id, ReviewRight updated) {
        ReviewRight existing = getById(id);
        existing.setRideId(updated.getRideId());
        existing.setReviewerId(updated.getReviewerId());
        existing.setRevieweeId(updated.getRevieweeId());
        if (updated.getStatus() != null) existing.setStatus(updated.getStatus());
        if (updated.getExpiresAt() != null) existing.setExpiresAt(updated.getExpiresAt());
        return reviewRightRepository.save(existing);
    }

    public ReviewRight updateStatus(String id, RightStatus status) {
        ReviewRight existing = getById(id);
        existing.setStatus(status);
        return reviewRightRepository.save(existing);
    }

    // DELETE
    public void delete(String id) {
        if (!reviewRightRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ReviewRight introuvable : " + id);
        }
        reviewRightRepository.deleteById(id);
    }
}