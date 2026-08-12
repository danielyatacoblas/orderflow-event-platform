package com.portfolio.orderflow.order.application.port.in;

import com.portfolio.orderflow.order.domain.Order;
import java.util.Optional;
import java.util.UUID;

public interface GetOrderQuery {
    Optional<Order> findById(UUID orderId);
}
