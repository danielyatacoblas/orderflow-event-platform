package com.portfolio.orderflow.payment.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments")
class PaymentJpaEntity {
    @Id UUID id;

    @Column(name = "order_id", nullable = false, unique = true)
    UUID orderId;

    @Column(name = "customer_id", nullable = false)
    UUID customerId;

    @Column(nullable = false, precision = 19, scale = 2)
    BigDecimal amount;

    @Column(nullable = false, length = 30)
    String status;

    @Column(name = "created_at", nullable = false)
    Instant createdAt;

    protected PaymentJpaEntity() {}
}
