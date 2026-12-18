package tn.esprit.autoloc.avis.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.avis.entity.Review;
import tn.esprit.autoloc.avis.entity.ReviewRight;
import tn.esprit.autoloc.avis.entity.TrustScore;
import tn.esprit.autoloc.avis.messaging.event.ReputationLowEvent;
import tn.esprit.autoloc.avis.messaging.event.ReviewCreatedEvent;
import tn.esprit.autoloc.avis.messaging.event.ReviewReminderEvent;
import tn.esprit.autoloc.avis.messaging.event.TrustScoreUpdatedEvent;

import java.time.Instant;
import java.util.UUID;

import static tn.esprit.autoloc.avis.messaging.MessagingConstants.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class AvisEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public boolean publishReviewCreated(Review review) {
        return send(RK_REVIEW_CREATED, new ReviewCreatedEvent(
                newId(), review.getId(), review.getRideId(), review.getReviewerId(),
                review.getRevieweeId(), review.getRating(), now()));
    }

    public boolean publishTrustScoreUpdated(TrustScore ts, String level) {
        return send(RK_TRUSTSCORE_UPDATED, new TrustScoreUpdatedEvent(
                newId(), ts.getUserId(), ts.getScore(), ts.getAverageRating(),
                ts.getReviewCount(), level, now()));
    }

    public boolean publishReputationLow(TrustScore ts) {
        return send(RK_REPUTATION_LOW, new ReputationLowEvent(
                newId(), ts.getUserId(), ts.getScore(), ts.getReviewCount(), now()));
    }

    public boolean publishReviewReminder(ReviewRight right) {
        return send(RK_REVIEW_REMINDER, new ReviewReminderEvent(
                newId(), right.getId(), right.getBookingId(), right.getRideId(),
                right.getReviewerId(), right.getExpiresAt().toInstant().toString()));
    }

    private boolean send(String routingKey, Object payload) {
        try {
            rabbitTemplate.convertAndSend(AVIS_EXCHANGE, routingKey, payload);
            log.info("Événement publié : {} -> {}", routingKey, payload);
            return true;
        } catch (AmqpException e) {
            log.warn("Publication de {} impossible (RabbitMQ indisponible ?) : {}", routingKey, e.getMessage());
            return false;
        }
    }

    private String newId() {
        return UUID.randomUUID().toString();
    }

    private String now() {
        return Instant.now().toString();
    }
}