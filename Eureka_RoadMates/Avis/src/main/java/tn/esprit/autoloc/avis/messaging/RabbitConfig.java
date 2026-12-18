package tn.esprit.autoloc.avis.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static tn.esprit.autoloc.avis.messaging.MessagingConstants.*;

@Configuration
public class RabbitConfig {

    // Messages en JSON
    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public TopicExchange avisExchange() {
        return new TopicExchange(AVIS_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange reservationExchange() {
        return new TopicExchange(RESERVATION_EXCHANGE, true, false);
    }

    // A1 : file de consommation des annulations
    @Bean
    public Queue bookingCancelledQueue() {
        return QueueBuilder.durable(BOOKING_CANCELLED_QUEUE).build();
    }

    @Bean
    public Binding bookingCancelledBinding() {
        return BindingBuilder.bind(bookingCancelledQueue())
                .to(reservationExchange()).with(RK_BOOKING_CANCELLED);
    }

    // A2 : files destinées aux MS Fidélité et Notification
    @Bean
    public Queue fideliteQueue() {
        return QueueBuilder.durable(FIDELITE_QUEUE).build();
    }

    @Bean
    public Binding fideliteReviewCreatedBinding() {
        return BindingBuilder.bind(fideliteQueue()).to(avisExchange()).with(RK_REVIEW_CREATED);
    }

    @Bean
    public Binding fideliteTrustScoreBinding() {
        return BindingBuilder.bind(fideliteQueue()).to(avisExchange()).with(RK_TRUSTSCORE_UPDATED);
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(NOTIFICATION_QUEUE).build();
    }

    @Bean
    public Binding notificationReviewCreatedBinding() {
        return BindingBuilder.bind(notificationQueue()).to(avisExchange()).with(RK_REVIEW_CREATED);
    }

    @Bean
    public Binding notificationLowReputationBinding() {
        return BindingBuilder.bind(notificationQueue()).to(avisExchange()).with(RK_REPUTATION_LOW);
    }

    @Bean
    public Binding notificationReminderBinding() {
        return BindingBuilder.bind(notificationQueue()).to(avisExchange()).with(RK_REVIEW_REMINDER);
    }
}