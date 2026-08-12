package com.portfolio.orderflow.inventory.adapter.out.persistence;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface StockSpringRepository extends JpaRepository<StockJpaEntity, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select stock from StockJpaEntity stock where stock.sku in :skus")
    List<StockJpaEntity> lockAllBySkuIn(@Param("skus") Collection<String> skus);
}
