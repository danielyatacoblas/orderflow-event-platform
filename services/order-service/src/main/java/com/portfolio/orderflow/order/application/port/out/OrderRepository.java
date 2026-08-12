package com.portfolio.orderflow.order.application.port.out;

import com.portfolio.orderflow.order.domain.Order;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    Optional<Order> findById(UUID orderId);

    Optional<Order> findByIdempotencyKey(String idempotencyKey);

    Order save(Order order);
}

