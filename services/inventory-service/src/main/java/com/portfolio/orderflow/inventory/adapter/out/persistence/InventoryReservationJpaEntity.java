package com.portfolio.orderflow.inventory.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory_reservations")
class InventoryReservationJpaEntity {

    @Id
    UUID id;

    @Column(name = "order_id", nullable = false, unique = true)
    UUID orderId;

    @Column(nullable = false, length = 30)
    String status;

    @Column(name = "created_at", nullable = false)
    Instant createdAt;

    protected InventoryReservationJpaEntity() {}
}
