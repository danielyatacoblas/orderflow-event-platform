package com.portfolio.orderflow.inventory.adapter.out.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface ProcessedEventSpringRepository extends JpaRepository<ProcessedEventJpaEntity, UUID> {}
