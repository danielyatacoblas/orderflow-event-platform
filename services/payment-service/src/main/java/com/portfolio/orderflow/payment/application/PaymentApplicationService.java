package com.portfolio.orderflow.payment.application;

import com.portfolio.orderflow.contracts.PaymentAuthorizedEvent;
import com.portfolio.orderflow.contracts.PaymentRejectedEvent;
import com.portfolio.orderflow.contracts.PaymentRequestedEvent;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
public class PaymentApplicationService {
    private final PaymentStore store;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public PaymentApplicationService(PaymentStore store, ObjectMapper objectMapper, Clock clock) {
        this.store = store;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Transactional
    public void handle(PaymentRequestedEvent event) {
        if (store.wasProcessed(event.eventId())) {
            return;
        }
        Instant now = clock.instant();
        PaymentStore.AuthorizationAttempt attempt =
                store.authorize(event.orderId(), event.customerId(), event.amount(), now);
        UUID responseId = UUID.randomUUID();
        if (attempt.authorized()) {
            append(
                    responseId,
                    event.orderId(),
                    "PaymentAuthorized.v1",
                    new PaymentAuthorizedEvent(
                            responseId, event.orderId(), attempt.paymentId(), now),
                    now);
        } else {
            append(
                    responseId,
                    event.orderId(),
                    "PaymentRejected.v1",
                    new PaymentRejectedEvent(responseId, event.orderId(), attempt.reason(), now),
                    now);
        }
        store.recordProcessed(event.eventId(), now);
    }

    @Transactional
    public PaymentStore.AccountView setCredit(UUID customerId, BigDecimal availableCredit) {
        if (availableCredit == null || availableCredit.signum() < 0) {
            throw new IllegalArgumentException("availableCredit must not be negative");
        }
        return store.setCredit(customerId, availableCredit);
    }

    @Transactional(readOnly = true)
    public Optional<PaymentStore.AccountView> findAccount(UUID customerId) {
        return store.findAccount(customerId);
    }

    @Transactional(readOnly = true)
    public Optional<PaymentStore.PaymentView> findPayment(UUID orderId) {
        return store.findByOrderId(orderId);
    }

    private void append(UUID id, UUID orderId, String type, Object event, Instant occurredAt) {
        try {
            store.appendOutbox(new PaymentStore.OutboxRecord(
                    id, orderId, type, objectMapper.writeValueAsString(event), occurredAt));
        } catch (JacksonException exception) {
            throw new IllegalStateException("Could not serialize payment event", exception);
        }
    }
}
