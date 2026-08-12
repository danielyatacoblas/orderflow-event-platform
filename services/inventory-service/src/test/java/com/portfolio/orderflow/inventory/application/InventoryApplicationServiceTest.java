package com.portfolio.orderflow.inventory.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.portfolio.orderflow.contracts.OrderCreatedEvent;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

class InventoryApplicationServiceTest {

    @Test
    void processesTheSameOrderEventOnlyOnce() {
        FakeStore store = new FakeStore();
        var service = new InventoryApplicationService(
                store,
                new ObjectMapper(),
                Clock.fixed(Instant.parse("2026-08-11T12:00:00Z"), ZoneOffset.UTC));
        var event = new OrderCreatedEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("20.00"),
                List.of(new OrderCreatedEvent.Line("SKU-1", 2)),
                Instant.parse("2026-08-11T12:00:00Z"));

        service.handle(event);
        service.handle(event);

        assertThat(store.reserveCalls).isOne();
        assertThat(store.outbox).hasSize(1);
        assertThat(store.processed).containsExactly(event.eventId());
    }

    private static final class FakeStore implements InventoryStore {
        private final Set<UUID> processed = new HashSet<>();
        private final List<OutboxRecord> outbox = new ArrayList<>();
        private int reserveCalls;

        @Override
        public boolean wasProcessed(UUID eventId) {
            return processed.contains(eventId);
        }

        @Override
        public ReservationAttempt reserve(UUID orderId, List<OrderCreatedEvent.Line> lines) {
            reserveCalls++;
            return ReservationAttempt.accepted(UUID.randomUUID());
        }

        @Override
        public void release(UUID orderId, List<OrderCreatedEvent.Line> lines) {}

        @Override
        public void recordProcessed(UUID eventId, Instant processedAt) {
            processed.add(eventId);
        }

        @Override
        public void appendOutbox(OutboxRecord event) {
            outbox.add(event);
        }

        @Override
        public StockView setStock(String sku, int available) {
            return new StockView(sku, available, 0);
        }

        @Override
        public Optional<StockView> findStock(String sku) {
            return Optional.empty();
        }
    }
}
