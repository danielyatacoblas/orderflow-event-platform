package com.portfolio.orderflow.inventory.adapter.out.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface InventoryOutboxSpringRepository extends JpaRepository<InventoryOutboxJpaEntity, UUID> {
    List<InventoryOutboxJpaEntity> findTop50ByPublishedAtIsNullOrderByOccurredAtAsc();
}
