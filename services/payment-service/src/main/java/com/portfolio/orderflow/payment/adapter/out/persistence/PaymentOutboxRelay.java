package com.portfolio.orderflow.payment.adapter.out.persistence;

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
class PaymentOutboxRelay {
    static final String PAYMENTS_TOPIC = "orderflow.payments.v1";

    private final PaymentOutboxPublisherStore store;
    private final KafkaTemplate<String, String> kafkaTemplate;

    PaymentOutboxRelay(PaymentOutboxPublisherStore store, KafkaTemplate<String, String> kafkaTemplate) {
        this.store = store;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelayString = "${orderflow.outbox.interval-ms:500}")
    void publishPendingEvents() {
        for (PaymentOutboxPublisherStore.PendingEvent event : store.pendingEvents()) {
            try {
                kafkaTemplate
                        .send(PAYMENTS_TOPIC, event.aggregateId().toString(), event.payload())
                        .get(10, TimeUnit.SECONDS);
                store.markPublished(event.id());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException exception) {
                throw new IllegalStateException("Could not publish payment outbox event", exception);
            }
        }
    }

    @Configuration
    static class TopicConfiguration {
        @Bean
        NewTopic paymentsTopic() {
            return TopicBuilder.name(PAYMENTS_TOPIC).partitions(3).replicas(1).build();
        }
    }
}
