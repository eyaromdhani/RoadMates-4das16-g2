package tn.esprit.autoloc.avis.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.avis.entity.ReviewRight;
import tn.esprit.autoloc.avis.entity.RightStatus;
import tn.esprit.autoloc.avis.messaging.event.BookingCancelledEvent;
import tn.esprit.autoloc.avis.repository.ReviewRightRepository;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingCancelledListener {

    private final ReviewRightRepository reviewRightRepository;

    // Idempotent : seuls les droits PENDING sont modifiés, un message reçu deux fois est sans effet
    @RabbitListener(queues = MessagingConstants.BOOKING_CANCELLED_QUEUE)
    public void onBookingCancelled(BookingCancelledEvent event) {
        if (event == null || event.bookingId() == null) {
            log.warn("Message booking.cancelled ignoré : bookingId manquant");
            return;
        }

        List<ReviewRight> pending = reviewRightRepository
                .findByBookingIdAndStatus(event.bookingId(), RightStatus.PENDING);
        pending.forEach(r -> r.setStatus(RightStatus.CANCELLED));
        reviewRightRepository.saveAll(pending);

        log.info("booking.cancelled (event {}) : {} droit(s) passé(s) à CANCELLED pour la réservation {}",
                event.eventId(), pending.size(), event.bookingId());
    }
}