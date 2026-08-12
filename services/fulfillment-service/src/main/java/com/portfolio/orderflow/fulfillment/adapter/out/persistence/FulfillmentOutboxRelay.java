package com.portfolio.orderflow.fulfillment.adapter.out.persistence;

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
class FulfillmentOutboxRelay {
    static final String FULFILLMENT_TOPIC = "orderflow.fulfillment.v1";

    private final FulfillmentOutboxPublisherStore store;
    private final KafkaTemplate<String, String> kafkaTemplate;

    FulfillmentOutboxRelay(
            FulfillmentOutboxPublisherStore store, KafkaTemplate<String, String> kafkaTemplate) {
        this.store = store;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelayString = "${orderflow.outbox.interval-ms:500}")
    void publishPendingEvents() {
        for (FulfillmentOutboxPublisherStore.PendingEvent event : store.pendingEvents()) {
            try {
                kafkaTemplate
                        .send(FULFILLMENT_TOPIC, event.orderId().toString(), event.payload())
                        .get(10, TimeUnit.SECONDS);
                store.markPublished(event.id());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException exception) {
                throw new IllegalStateException("Could not publish fulfillment event", exception);
            }
        }
    }

    @Configuration
    static class TopicConfiguration {
        @Bean
        NewTopic fulfillmentTopic() {
            return TopicBuilder.name(FULFILLMENT_TOPIC).partitions(3).replicas(1).build();
        }

        @Bean
        NewTopic fulfillmentRequestsTopic() {
            return TopicBuilder.name("orderflow.fulfillment-requests.v1")
                    .partitions(3)
                    .replicas(1)
                    .build();
        }
    }
}
