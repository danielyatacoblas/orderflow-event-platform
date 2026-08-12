package com.portfolio.orderflow.order.application.port.out;

import com.portfolio.orderflow.order.domain.OutboxEvent;

public interface OutboxEventRepository {
    void append(OutboxEvent event);
}

