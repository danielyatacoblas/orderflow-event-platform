package com.portfolio.orderflow.payment.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.portfolio.orderflow.contracts.PaymentRequestedEvent;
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

class PaymentApplicationServiceTest {
    @Test
    void authorizesTheSamePaymentRequestOnlyOnce() {
        FakeStore store = new FakeStore();
        var service = new PaymentApplicationService(
                store,
                new ObjectMapper(),
                Clock.fixed(Instant.parse("2026-08-11T12:00:00Z"), ZoneOffset.UTC));
        var event = new PaymentRequestedEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("39.80"),
                Instant.parse("2026-08-11T12:00:00Z"));

        service.handle(event);
        service.handle(event);

        assertThat(store.authorizeCalls).isOne();
        assertThat(store.outbox).hasSize(1);
        assertThat(store.processed).containsExactly(event.eventId());
    }

    private static final class FakeStore implements PaymentStore {
        private final Set<UUID> processed = new HashSet<>();
        private final List<OutboxRecord> outbox = new ArrayList<>();
        private int authorizeCalls;

        @Override
        public boolean wasProcessed(UUID eventId) {
            return processed.contains(eventId);
        }

        @Override
        public AuthorizationAttempt authorize(
                UUID orderId, UUID customerId, BigDecimal amount, Instant now) {
            authorizeCalls++;
            return AuthorizationAttempt.accepted(UUID.randomUUID());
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
        public AccountView setCredit(UUID customerId, BigDecimal availableCredit) {
            return new AccountView(customerId, availableCredit);
        }

        @Override
        public Optional<AccountView> findAccount(UUID customerId) {
            return Optional.empty();
        }

        @Override
        public Optional<PaymentView> findByOrderId(UUID orderId) {
            return Optional.empty();
        }
    }
}
