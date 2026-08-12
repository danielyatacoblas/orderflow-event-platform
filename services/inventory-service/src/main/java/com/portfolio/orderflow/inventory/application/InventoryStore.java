package com.portfolio.orderflow.inventory.application;

import com.portfolio.orderflow.contracts.OrderCreatedEvent;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryStore {

    boolean wasProcessed(UUID eventId);

    ReservationAttempt reserve(UUID orderId, List<OrderCreatedEvent.Line> lines);

    void release(UUID orderId, List<OrderCreatedEvent.Line> lines);

    void recordProcessed(UUID eventId, Instant processedAt);

    void appendOutbox(OutboxRecord event);

    StockView setStock(String sku, int available);

    Optional<StockView> findStock(String sku);

    record ReservationAttempt(boolean reserved, UUID reservationId, String reason) {
        public static ReservationAttempt accepted(UUID reservationId) {
            return new ReservationAttempt(true, reservationId, null);
        }

        public static ReservationAttempt rejected(String reason) {
            return new ReservationAttempt(false, null, reason);
        }
    }

    record OutboxRecord(
            UUID id, UUID aggregateId, String eventType, String payload, Instant occurredAt) {}

    record StockView(String sku, int available, long version) {}
}
