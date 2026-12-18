res.end(JSON.stringify({ rideId: m[1], confirmedBookings: 2, seatsBooked: 3,
    bookings: [
        { bookingId: 12, passengerId: "42", seats: 2, status: "CONFIRMEE" },
        { bookingId: 13, passengerId: "43", seats: 1, status: "CONFIRMEE" }
    ] }));