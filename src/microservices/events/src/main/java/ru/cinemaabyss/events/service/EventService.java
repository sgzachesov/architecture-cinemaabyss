package ru.cinemaabyss.events.service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ru.cinemaabyss.events.model.Event;
import ru.cinemaabyss.events.model.EventResponse;

@Service
public class EventService {

    private static final Logger log = LoggerFactory.getLogger(EventService.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public EventService(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public EventResponse publish(String topic, String type, Map<String, Object> payload) {
        Object idValue = extractId(payload);
        String eventId = type + "-" + idValue + "-" + UUID.randomUUID().toString().substring(0, 8);
        Event event = new Event(eventId, type, Instant.now().toString(), payload);
        String key = type + "-" + idValue;
        String value;
        try {
            value = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize event", e);
        }

        SendResult<String, String> result;
        try {
            result = kafkaTemplate.send(topic, key, value).get(10, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to publish event to topic " + topic, e);
        }

        EventResponse response = new EventResponse();
        response.setStatus("success");
        response.setPartition(result.getRecordMetadata().partition());
        response.setOffset(result.getRecordMetadata().offset());
        response.setEvent(event);

        log.info("Published event id={} to topic={} partition={} offset={}",
                eventId, topic, response.getPartition(), response.getOffset());
        return response;
    }

    private Object extractId(Map<String, Object> payload) {
        for (String key : new String[]{"user_id", "movie_id", "payment_id", "id"}) {
            if (payload != null && payload.containsKey(key)) {
                return payload.get(key);
            }
        }
        return "event";
    }
}