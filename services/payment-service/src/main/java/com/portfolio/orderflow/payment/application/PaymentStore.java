package com.portfolio.orderflow.payment.application;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface PaymentStore {
    boolean wasProcessed(UUID eventId);

    AuthorizationAttempt authorize(UUID orderId, UUID customerId, BigDecimal amount, Instant now);

    void recordProcessed(UUID eventId, Instant processedAt);

    void appendOutbox(OutboxRecord event);

    AccountView setCredit(UUID customerId, BigDecimal availableCredit);

    Optional<AccountView> findAccount(UUID customerId);

    Optional<PaymentView> findByOrderId(UUID orderId);

    record AuthorizationAttempt(boolean authorized, UUID paymentId, String reason) {
        public static AuthorizationAttempt accepted(UUID paymentId) {
            return new AuthorizationAttempt(true, paymentId, null);
        }

        public static AuthorizationAttempt rejected(String reason) {
            return new AuthorizationAttempt(false, null, reason);
        }
    }

    record OutboxRecord(
            UUID id, UUID aggregateId, String eventType, String payload, Instant occurredAt) {}

    record AccountView(UUID customerId, BigDecimal availableCredit) {}

    record PaymentView(UUID id, UUID orderId, UUID customerId, BigDecimal amount, String status) {}
}
