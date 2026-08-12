package com.portfolio.orderflow.inventory.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "inventory_stock")
class StockJpaEntity {

    @Id
    @Column(length = 80)
    String sku;

    @Column(nullable = false)
    int available;

    @Version
    long version;

    protected StockJpaEntity() {}
}
