package com.clothingstore.repositories.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KafkaOrderEventPublisherTest {

    private static final String PAYLOAD = "{\"orderId\":7,\"orderCode\":\"ORD-7\"}";

    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);
    private final KafkaOrderEventPublisher publisher = new KafkaOrderEventPublisher(kafkaTemplate, new ObjectMapper());

    @AfterEach
    void leaveTransaction() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void waitsForTheCommitInsideATransaction() {
        when(kafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(new CompletableFuture<>());
        TransactionSynchronizationManager.initSynchronization();

        publisher.publish(7L, "ORD-7");
        verify(kafkaTemplate, never()).send(anyString(), anyString(), anyString());

        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        verify(kafkaTemplate).send("orders", "ORD-7", PAYLOAD);
    }

    @Test
    void sendsAtOnceOutsideATransaction() {
        when(kafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker down")));

        publisher.publish(7L, "ORD-7");

        verify(kafkaTemplate).send("orders", "ORD-7", PAYLOAD);
    }
}
