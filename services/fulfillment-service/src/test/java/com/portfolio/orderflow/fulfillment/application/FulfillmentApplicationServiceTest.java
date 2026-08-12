package com.portfolio.orderflow.fulfillment.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.portfolio.orderflow.contracts.FulfillmentRequestedEvent;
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

class FulfillmentApplicationServiceTest {
    @Test
    void createsOneDispatchForARedeliveredRequest() {
        FakeStore store = new FakeStore();
        var service = new FulfillmentApplicationService(
                store,
                new ObjectMapper(),
                Clock.fixed(Instant.parse("2026-08-11T12:00:00Z"), ZoneOffset.UTC));
        var event = new FulfillmentRequestedEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                List.of(),
                Instant.parse("2026-08-11T12:00:00Z"));

        service.handle(event);
        service.handle(event);

        assertThat(store.createCalls).isOne();
        assertThat(store.outbox).hasSize(1);
    }

    private static final class FakeStore implements FulfillmentStore {
        private final Set<UUID> processed = new HashSet<>();
        private final List<OutboxRecord> outbox = new ArrayList<>();
        private int createCalls;

        @Override
        public boolean wasProcessed(UUID eventId) {
            return processed.contains(eventId);
        }

        @Override
        public FulfillmentView create(UUID orderId, UUID customerId, Instant createdAt) {
            createCalls++;
            return new FulfillmentView(
                    UUID.randomUUID(), orderId, customerId, "READY_FOR_DISPATCH", "OF-TEST");
        }

        @Override
        public void recordProcessed(UUID eventId, Instant processedAt) {
            processed.add(eventId);
        }

        @Override
        public void appendOutbox(OutboxRecord event) {
            outbox.add(event);
        }

        @Override
        public Optional<FulfillmentView> findByOrderId(UUID orderId) {
            return Optional.empty();
        }
    }
}
