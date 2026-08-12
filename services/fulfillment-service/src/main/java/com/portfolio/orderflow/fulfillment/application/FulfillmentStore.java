package com.portfolio.orderflow.fulfillment.application;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface FulfillmentStore {
    boolean wasProcessed(UUID eventId);

    FulfillmentView create(UUID orderId, UUID customerId, Instant createdAt);

    void recordProcessed(UUID eventId, Instant processedAt);

    void appendOutbox(OutboxRecord event);

    Optional<FulfillmentView> findByOrderId(UUID orderId);

    record FulfillmentView(
            UUID id, UUID orderId, UUID customerId, String status, String trackingCode) {}

    record OutboxRecord(UUID id, UUID orderId, String payload, Instant occurredAt) {}
}
