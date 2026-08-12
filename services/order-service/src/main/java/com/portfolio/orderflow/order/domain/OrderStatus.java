package com.portfolio.orderflow.order.domain;

public enum OrderStatus {
    PENDING,
    INVENTORY_RESERVED,
    REJECTED_INVENTORY,
    PAID,
    REJECTED_PAYMENT,
    FULFILLED
}
