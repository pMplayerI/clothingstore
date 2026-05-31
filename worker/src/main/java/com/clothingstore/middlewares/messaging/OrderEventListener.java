package com.clothingstore.middlewares.messaging;

import com.clothingstore.services.order.ProcessOrderEventUseCase;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private final ObjectMapper objectMapper;
    private final ProcessOrderEventUseCase processOrderEvent;

    public OrderEventListener(ObjectMapper objectMapper, ProcessOrderEventUseCase processOrderEvent) {
        this.objectMapper = objectMapper;
        this.processOrderEvent = processOrderEvent;
    }

    @KafkaListener(topics = "orders", groupId = "clothingstore-worker", autoStartup = "${app.kafka.listeners-enabled:false}")
    public void handle(String orderEvent) {
        OrderEvent event = read(orderEvent);
        processOrderEvent.execute(event.orderId());
    }

    private OrderEvent read(String orderEvent) {
        try {
            return objectMapper.readValue(orderEvent.replace("ï»¿", "").trim(), OrderEvent.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Cannot read order event", exception);
        }
    }
}


