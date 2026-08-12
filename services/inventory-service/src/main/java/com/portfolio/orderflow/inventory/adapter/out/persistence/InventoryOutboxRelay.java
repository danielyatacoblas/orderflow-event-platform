package com.portfolio.orderflow.inventory.adapter.out.persistence;

import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "orderflow.outbox.enabled", havingValue = "true", matchIfMissing = true)
class InventoryOutboxRelay {

    static final String INVENTORY_TOPIC = "orderflow.inventory.v1";

    private final InventoryOutboxPublisherStore store;
    private final KafkaTemplate<String, String> kafkaTemplate;

    InventoryOutboxRelay(
            InventoryOutboxPublisherStore store, KafkaTemplate<String, String> kafkaTemplate) {
        this.store = store;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelayString = "${orderflow.outbox.interval-ms:500}")
    void publishPendingEvents() {
        for (InventoryOutboxPublisherStore.PendingEvent event : store.pendingEvents()) {
            try {
                kafkaTemplate
                        .send(INVENTORY_TOPIC, event.aggregateId().toString(), event.payload())
                        .get(10, TimeUnit.SECONDS);
                store.markPublished(event.id());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException exception) {
                throw new IllegalStateException("Could not publish inventory outbox event", exception);
            }
        }
    }

    @Configuration
    static class TopicConfiguration {
        @Bean
        NewTopic inventoryTopic() {
            return TopicBuilder.name(INVENTORY_TOPIC).partitions(3).replicas(1).build();
        }
    }
}
