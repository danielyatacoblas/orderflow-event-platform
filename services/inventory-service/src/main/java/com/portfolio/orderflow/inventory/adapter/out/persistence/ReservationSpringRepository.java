package com.portfolio.orderflow.inventory.adapter.out.persistence;

import java.util.UUID;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface ReservationSpringRepository extends JpaRepository<InventoryReservationJpaEntity, UUID> {
    Optional<InventoryReservationJpaEntity> findByOrderId(UUID orderId);
}
