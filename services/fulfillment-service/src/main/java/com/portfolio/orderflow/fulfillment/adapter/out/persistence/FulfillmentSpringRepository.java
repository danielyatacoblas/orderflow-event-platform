package com.portfolio.orderflow.fulfillment.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface FulfillmentSpringRepository extends JpaRepository<FulfillmentJpaEntity, UUID> {
    Optional<FulfillmentJpaEntity> findByOrderId(UUID orderId);
}
