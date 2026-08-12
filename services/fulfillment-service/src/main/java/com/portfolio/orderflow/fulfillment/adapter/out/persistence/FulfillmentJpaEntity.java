package com.portfolio.orderflow.fulfillment.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "fulfillments")
class FulfillmentJpaEntity {
    @Id UUID id;

    @Column(name = "order_id", nullable = false, unique = true)
    UUID orderId;

    @Column(name = "customer_id", nullable = false)
    UUID customerId;

    @Column(nullable = false, length = 30)
    String status;

    @Column(name = "tracking_code", nullable = false, unique = true, length = 40)
    String trackingCode;

    @Column(name = "created_at", nullable = false)
    Instant createdAt;

    protected FulfillmentJpaEntity() {}
}
