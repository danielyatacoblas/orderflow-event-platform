package com.portfolio.orderflow.fulfillment.adapter.out.persistence;

import com.portfolio.orderflow.fulfillment.application.FulfillmentStore;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaFulfillmentStore implements FulfillmentStore {
    private final FulfillmentSpringRepository fulfillments;
    private final FulfillmentProcessedEventSpringRepository processedEvents;
    private final FulfillmentOutboxSpringRepository outbox;

    JpaFulfillmentStore(
            FulfillmentSpringRepository fulfillments,
            FulfillmentProcessedEventSpringRepository processedEvents,
            FulfillmentOutboxSpringRepository outbox) {
        this.fulfillments = fulfillments;
        this.processedEvents = processedEvents;
        this.outbox = outbox;
    }

    @Override
    public boolean wasProcessed(UUID eventId) {
        return processedEvents.existsById(eventId);
    }

    @Override
    public FulfillmentView create(UUID orderId, UUID customerId, Instant createdAt) {
        Optional<FulfillmentJpaEntity> existing = fulfillments.findByOrderId(orderId);
        if (existing.isPresent()) {
            return toView(existing.orElseThrow());
        }
        FulfillmentJpaEntity entity = new FulfillmentJpaEntity();
        entity.id = UUID.randomUUID();
        entity.orderId = orderId;
        entity.customerId = customerId;
        entity.status = "READY_FOR_DISPATCH";
        entity.trackingCode = "OF-" + entity.id.toString().substring(0, 12).toUpperCase();
        entity.createdAt = createdAt;
        return toView(fulfillments.save(entity));
    }

    @Override
    public void recordProcessed(UUID eventId, Instant processedAt) {
        FulfillmentProcessedEventJpaEntity entity = new FulfillmentProcessedEventJpaEntity();
        entity.id = eventId;
        entity.processedAt = processedAt;
        processedEvents.save(entity);
    }

    @Override
    public void appendOutbox(OutboxRecord event) {
        FulfillmentOutboxJpaEntity entity = new FulfillmentOutboxJpaEntity();
        entity.id = event.id();
        entity.orderId = event.orderId();
        entity.payload = event.payload();
        entity.occurredAt = event.occurredAt();
        outbox.save(entity);
    }

    @Override
    public Optional<FulfillmentView> findByOrderId(UUID orderId) {
        return fulfillments.findByOrderId(orderId).map(JpaFulfillmentStore::toView);
    }

    private static FulfillmentView toView(FulfillmentJpaEntity entity) {
        return new FulfillmentView(
                entity.id, entity.orderId, entity.customerId, entity.status, entity.trackingCode);
    }
}
