package com.portfolio.orderflow.payment.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_processed_events")
class PaymentProcessedEventJpaEntity {
    @Id UUID id;

    @Column(name = "processed_at", nullable = false)
    Instant processedAt;

    protected PaymentProcessedEventJpaEntity() {}
}
