package ru.cinemaabyss.events.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EventConsumer {

    private static final Logger log = LoggerFactory.getLogger(EventConsumer.class);

    @KafkaListener(topics = {"movie-events", "user-events", "payment-events"})
    public void consume(String message) {
        log.info("Consumed event from Kafka: {}", message);
    }
}