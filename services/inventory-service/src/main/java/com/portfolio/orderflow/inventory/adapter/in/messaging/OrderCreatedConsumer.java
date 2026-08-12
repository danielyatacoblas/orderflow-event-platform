package com.portfolio.orderflow.inventory.adapter.in.messaging;

import com.portfolio.orderflow.contracts.OrderCreatedEvent;
import com.portfolio.orderflow.inventory.application.InventoryApplicationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
class OrderCreatedConsumer {

    private final ObjectMapper objectMapper;
    private final InventoryApplicationService service;

    OrderCreatedConsumer(ObjectMapper objectMapper, InventoryApplicationService service) {
        this.objectMapper = objectMapper;
        this.service = service;
    }

    @KafkaListener(topics = "orderflow.orders.v1", groupId = "inventory-service-v1")
    void consume(String payload) throws JacksonException {
        service.handle(objectMapper.readValue(payload, OrderCreatedEvent.class));
    }
}
