package com.portfolio.orderflow.order.adapter.in.web;

import java.io.Serial;
import java.util.UUID;

public class OrderNotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public OrderNotFoundException(UUID orderId) {
        super("Order %s was not found".formatted(orderId));
    }
}
