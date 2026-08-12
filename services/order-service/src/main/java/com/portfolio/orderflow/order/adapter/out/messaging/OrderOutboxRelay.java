package com.portfolio.orderflow.order.adapter.out.messaging;

import com.portfolio.orderflow.order.adapter.out.persistence.OutboxPublisherStore;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "orderflow.outbox.enabled", havingValue = "true", matchIfMissing = true)
class OrderOutboxRelay {

    private final OutboxPublisherStore store;
    private final KafkaTemplate<String, String> kafkaTemplate;

    OrderOutboxRelay(OutboxPublisherStore store, KafkaTemplate<String, String> kafkaTemplate) {
        this.store = store;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelayString = "${orderflow.outbox.interval-ms:500}")
    void publishPendingEvents() {
        for (OutboxPublisherStore.PendingEvent event : store.pendingEvents()) {
            try {
                kafkaTemplate
                        .send(topicFor(event.eventType()), event.aggregateId().toString(), event.payload())
                        .get(10, TimeUnit.SECONDS);
                store.markPublished(event.id());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException exception) {
                throw new IllegalStateException("Could not publish order outbox event", exception);
            }
        }
    }

    private static String topicFor(String eventType) {
        return switch (eventType) {
            case "OrderCreated.v1" -> OrderKafkaTopics.ORDERS_TOPIC;
            case "PaymentRequested.v1" -> OrderKafkaTopics.PAYMENT_REQUESTS_TOPIC;
            case "InventoryReleaseRequested.v1" -> OrderKafkaTopics.INVENTORY_COMMANDS_TOPIC;
            case "FulfillmentRequested.v1" -> OrderKafkaTopics.FULFILLMENT_REQUESTS_TOPIC;
            default -> throw new IllegalArgumentException("No topic configured for " + eventType);
        };
    }
}
