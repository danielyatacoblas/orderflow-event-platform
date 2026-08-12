package com.portfolio.orderflow.order.application.port.out;

public interface EventSerializer {
    String serialize(Object event);
}
