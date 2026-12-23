package com.clothingstore.repositories.messaging;

import com.clothingstore.repositories.messaging.OrderEventPublisher;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class KafkaOrderEventPublisher implements OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaOrderEventPublisher.class);
    private static final String TOPIC = "orders";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaOrderEventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Inside a transaction the event waits for the commit. Sent any earlier, the worker can read the
     * event before the order row exists, give up on it, and leave the order pending forever.
     */
    @Override
    public void publish(Long orderId, String orderCode) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            send(orderId, orderCode);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                send(orderId, orderCode);
            }
        });
    }

    private void send(Long orderId, String orderCode) {
        try {
            String payload = objectMapper.writeValueAsString(new OrderEvent(orderId, orderCode));
            kafkaTemplate.send(TOPIC, orderCode, payload).whenComplete((result, failure) -> {
                if (failure != null) {
                    log.error("Order event for order {} was not delivered; the pending-order sweep will retry it", orderId, failure);
                }
            });
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Cannot publish order event", exception);
        }
    }
}
