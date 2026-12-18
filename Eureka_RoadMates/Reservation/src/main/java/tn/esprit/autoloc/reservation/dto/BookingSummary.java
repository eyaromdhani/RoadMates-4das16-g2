package tn.esprit.autoloc.reservation.dto;

public record BookingSummary (
        Long rideId,
    long totalBookings,
    long confirmedBookings,
    int confirmedSeats
){}
