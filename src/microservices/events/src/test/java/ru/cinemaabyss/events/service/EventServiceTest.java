package ru.cinemaabyss.events.service;

import java.util.Map;

import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.util.concurrent.SettableListenableFuture;

import com.fasterxml.jackson.databind.ObjectMapper;

import ru.cinemaabyss.events.model.EventResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EventServiceTest {

    @SuppressWarnings("unchecked")
    @Test
    void publishReturnsSuccess() {
        KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);
        SettableListenableFuture<SendResult<String, String>> future = new SettableListenableFuture<>();
        RecordMetadata metadata = new RecordMetadata(
                new TopicPartition("movie-events", 0), 0L, 7L, 0L, 0L, 0);
        SendResult<String, String> result = new SendResult<>(null, metadata);
        future.set(result);
        when(kafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(future);

        EventService eventService = new EventService(kafkaTemplate, new ObjectMapper());
        EventResponse response = eventService.publish("movie-events", "movie",
                Map.of("movie_id", 1, "action", "viewed"));

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(0, response.getPartition());
        assertEquals(7L, response.getOffset());
        assertNotNull(response.getEvent());
        assertEquals("movie", response.getEvent().getType());
        assertEquals(1, response.getEvent().getPayload().get("movie_id"));
    }
}