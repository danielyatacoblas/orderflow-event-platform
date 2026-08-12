package com.portfolio.orderflow.inventory.application;

import com.portfolio.orderflow.contracts.InventoryRejectedEvent;
import com.portfolio.orderflow.contracts.InventoryReleaseRequestedEvent;
import com.portfolio.orderflow.contracts.InventoryReservedEvent;
import com.portfolio.orderflow.contracts.OrderCreatedEvent;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
public class InventoryApplicationService {

    private final InventoryStore store;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public InventoryApplicationService(InventoryStore store, ObjectMapper objectMapper, Clock clock) {
        this.store = store;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Transactional
    public void handle(OrderCreatedEvent event) {
        if (store.wasProcessed(event.eventId())) {
            return;
        }

        Instant now = clock.instant();
        InventoryStore.ReservationAttempt attempt = store.reserve(event.orderId(), event.lines());
        UUID responseEventId = UUID.randomUUID();
        if (attempt.reserved()) {
            var response = new InventoryReservedEvent(
                    responseEventId, event.orderId(), attempt.reservationId(), now);
            store.appendOutbox(new InventoryStore.OutboxRecord(
                    responseEventId,
                    event.orderId(),
                    "InventoryReserved.v1",
                    serialize(response),
                    now));
        } else {
            var response = new InventoryRejectedEvent(
                    responseEventId, event.orderId(), attempt.reason(), now);
            store.appendOutbox(new InventoryStore.OutboxRecord(
                    responseEventId,
                    event.orderId(),
                    "InventoryRejected.v1",
                    serialize(response),
                    now));
        }
        store.recordProcessed(event.eventId(), now);
    }

    @Transactional
    public void handleRelease(InventoryReleaseRequestedEvent event) {
        if (store.wasProcessed(event.eventId())) {
            return;
        }
        Instant now = clock.instant();
        store.release(event.orderId(), event.lines());
        store.recordProcessed(event.eventId(), now);
    }

    @Transactional
    public InventoryStore.StockView setStock(String sku, int available) {
        if (available < 0) {
            throw new IllegalArgumentException("available must not be negative");
        }
        return store.setStock(normalizeSku(sku), available);
    }

    @Transactional(readOnly = true)
    public Optional<InventoryStore.StockView> findStock(String sku) {
        return store.findStock(normalizeSku(sku));
    }

    private String serialize(Object event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JacksonException exception) {
            throw new IllegalStateException("Could not serialize inventory event", exception);
        }
    }

    private static String normalizeSku(String sku) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("sku must not be blank");
        }
        return sku.trim().toUpperCase(java.util.Locale.ROOT);
    }
}
