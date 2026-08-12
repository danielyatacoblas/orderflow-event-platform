package com.portfolio.orderflow.order.application.port.in;

import com.portfolio.orderflow.order.domain.Order;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface CreateOrderUseCase {

    CreateResult create(CreateCommand command);

    record CreateCommand(UUID customerId, String idempotencyKey, List<Line> lines) {
        public record Line(String sku, int quantity, BigDecimal unitPrice) {}
    }

    record CreateResult(Order order, boolean created) {}
}
