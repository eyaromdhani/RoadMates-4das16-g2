package tn.esprit.autoloc.avis.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.avis.client.ReservationClient;
import tn.esprit.autoloc.avis.client.TrajetsClient;
import tn.esprit.autoloc.avis.client.dto.BookingDto;
import tn.esprit.autoloc.avis.client.dto.RideDto;
import tn.esprit.autoloc.avis.dto.DriverDashboardDto;
import tn.esprit.autoloc.avis.dto.RideStatsDto;
import tn.esprit.autoloc.avis.entity.Review;
import tn.esprit.autoloc.avis.entity.TrustScore;
import tn.esprit.autoloc.avis.repository.ReviewRepository;
import tn.esprit.autoloc.avis.repository.TrustScoreRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DriverDashboardService {

    private static final double LOW_RATING_THRESHOLD = 3.0;

    private final TrajetsClient trajetsClient;
    private final ReservationClient reservationClient;
    private final ReviewRepository reviewRepository;
    private final TrustScoreRepository trustScoreRepository;

    @Value("${bookings.cancelled-statuses:CANCELLED,ANNULEE}")
    private List<String> cancelledStatuses;

    public DriverDashboardDto getDashboard(String driverId) {
        List<RideDto> rides = trajetsClient.getRidesByDriver(driverId);
        List<RideStatsDto> stats = new ArrayList<>();

        int totalOffered = 0;
        int totalBooked = 0;
        int totalReviews = 0;

        for (RideDto ride : rides) {
            int seatsTotal = ride.getSeatsTotal() == null ? 0 : ride.getSeatsTotal();

            // Places réellement réservées (MS Réservation), hors annulations
            List<BookingDto> bookings = reservationClient.getBookingsByRide(ride.getId());
            int booked = bookings.stream()
                    .filter(b -> b.getStatus() == null || cancelledStatuses.stream()
                            .noneMatch(s -> s.trim().equalsIgnoreCase(b.getStatus())))
                    .mapToInt(b -> b.getSeats() == null ? 0 : b.getSeats())
                    .sum();

            // Avis reçus par ce conducteur sur ce trajet (données locales)
            List<Review> reviews = reviewRepository.findByRideId(ride.getId()).stream()
                    .filter(r -> driverId.equals(r.getRevieweeId()))
                    .toList();
            Double avg = reviews.isEmpty() ? null
                    : round(reviews.stream().mapToInt(Review::getRating).average().orElse(0));

            totalOffered += seatsTotal;
            totalBooked += booked;
            totalReviews += reviews.size();

            stats.add(RideStatsDto.builder()
                    .rideId(ride.getId())
                    .fromCity(ride.getFromCity())
                    .toCity(ride.getToCity())
                    .departure(ride.getDepartureDatetime())
                    .seatsTotal(seatsTotal)
                    .seatsBooked(booked)
                    .fillRate(seatsTotal > 0 ? round(booked * 100.0 / seatsTotal) : 0)
                    .reviewCount(reviews.size())
                    .averageRating(avg)
                    .flagged(avg != null && avg < LOW_RATING_THRESHOLD)
                    .build());
        }

        stats.sort(Comparator.comparing(RideStatsDto::getAverageRating,
                Comparator.nullsLast(Comparator.reverseOrder())));

        TrustScore ts = trustScoreRepository.findById(driverId).orElse(null);

        return DriverDashboardDto.builder()
                .driverId(driverId)
                .trustScore(ts == null ? null : ts.getScore())
                .level(TrustLevel.of(ts))
                .totalRides(rides.size())
                .totalSeatsOffered(totalOffered)
                .totalSeatsBooked(totalBooked)
                .globalFillRate(totalOffered > 0 ? round(totalBooked * 100.0 / totalOffered) : 0)
                .totalReviews(totalReviews)
                .rides(stats)
                .build();
    }

    private double round(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}