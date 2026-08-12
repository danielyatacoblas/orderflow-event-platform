package com.portfolio.orderflow.payment.adapter.out.persistence;

import com.portfolio.orderflow.payment.application.PaymentStore;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaPaymentStore implements PaymentStore {
    private final PaymentAccountSpringRepository accounts;
    private final PaymentSpringRepository payments;
    private final PaymentProcessedEventSpringRepository processedEvents;
    private final PaymentOutboxSpringRepository outbox;

    JpaPaymentStore(
            PaymentAccountSpringRepository accounts,
            PaymentSpringRepository payments,
            PaymentProcessedEventSpringRepository processedEvents,
            PaymentOutboxSpringRepository outbox) {
        this.accounts = accounts;
        this.payments = payments;
        this.processedEvents = processedEvents;
        this.outbox = outbox;
    }

    @Override
    public boolean wasProcessed(UUID eventId) {
        return processedEvents.existsById(eventId);
    }

    @Override
    public AuthorizationAttempt authorize(
            UUID orderId, UUID customerId, BigDecimal amount, Instant now) {
        Optional<PaymentAccountJpaEntity> accountResult = accounts.lockByCustomerId(customerId);
        if (accountResult.isEmpty()) {
            saveRejectedPayment(orderId, customerId, amount, now);
            return AuthorizationAttempt.rejected("ACCOUNT_NOT_FOUND");
        }
        PaymentAccountJpaEntity account = accountResult.orElseThrow();
        if (account.availableCredit.compareTo(amount) < 0) {
            saveRejectedPayment(orderId, customerId, amount, now);
            return AuthorizationAttempt.rejected("INSUFFICIENT_CREDIT");
        }
        account.availableCredit = account.availableCredit.subtract(amount);
        PaymentJpaEntity payment = basePayment(orderId, customerId, amount, now);
        payment.status = "AUTHORIZED";
        payments.save(payment);
        return AuthorizationAttempt.accepted(payment.id);
    }

    private void saveRejectedPayment(
            UUID orderId, UUID customerId, BigDecimal amount, Instant now) {
        PaymentJpaEntity payment = basePayment(orderId, customerId, amount, now);
        payment.status = "REJECTED";
        payments.save(payment);
    }

    private static PaymentJpaEntity basePayment(
            UUID orderId, UUID customerId, BigDecimal amount, Instant now) {
        PaymentJpaEntity payment = new PaymentJpaEntity();
        payment.id = UUID.randomUUID();
        payment.orderId = orderId;
        payment.customerId = customerId;
        payment.amount = amount;
        payment.createdAt = now;
        return payment;
    }

    @Override
    public void recordProcessed(UUID eventId, Instant processedAt) {
        PaymentProcessedEventJpaEntity entity = new PaymentProcessedEventJpaEntity();
        entity.id = eventId;
        entity.processedAt = processedAt;
        processedEvents.save(entity);
    }

    @Override
    public void appendOutbox(OutboxRecord event) {
        PaymentOutboxJpaEntity entity = new PaymentOutboxJpaEntity();
        entity.id = event.id();
        entity.aggregateId = event.aggregateId();
        entity.eventType = event.eventType();
        entity.payload = event.payload();
        entity.occurredAt = event.occurredAt();
        outbox.save(entity);
    }

    @Override
    public AccountView setCredit(UUID customerId, BigDecimal availableCredit) {
        PaymentAccountJpaEntity entity =
                accounts.findById(customerId).orElseGet(PaymentAccountJpaEntity::new);
        entity.customerId = customerId;
        entity.availableCredit = availableCredit;
        PaymentAccountJpaEntity saved = accounts.save(entity);
        return new AccountView(saved.customerId, saved.availableCredit);
    }

    @Override
    public Optional<AccountView> findAccount(UUID customerId) {
        return accounts.findById(customerId)
                .map(account -> new AccountView(account.customerId, account.availableCredit));
    }

    @Override
    public Optional<PaymentView> findByOrderId(UUID orderId) {
        return payments.findByOrderId(orderId)
                .map(payment -> new PaymentView(
                        payment.id,
                        payment.orderId,
                        payment.customerId,
                        payment.amount,
                        payment.status));
    }
}
