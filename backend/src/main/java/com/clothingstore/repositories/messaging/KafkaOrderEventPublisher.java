package com.clothingstore.repositories.messaging;

import com.clothingstore.repositories.messaging.OrderEventPublisher;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaOrderEventPublisher implements OrderEventPublisher {

    private static final String TOPIC = "orders";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaOrderEventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publish(Long orderId, String orderCode) {
        try {
            kafkaTemplate.send(TOPIC, orderCode, objectMapper.writeValueAsString(new OrderEvent(orderId, orderCode)));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Cannot publish order event", exception);
        }
    }
}
