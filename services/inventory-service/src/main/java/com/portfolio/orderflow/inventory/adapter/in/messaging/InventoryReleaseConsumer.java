package com.portfolio.orderflow.inventory.adapter.in.messaging;

import com.portfolio.orderflow.contracts.InventoryReleaseRequestedEvent;
import com.portfolio.orderflow.inventory.application.InventoryApplicationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
class InventoryReleaseConsumer {
    private final ObjectMapper objectMapper;
    private final InventoryApplicationService service;

    InventoryReleaseConsumer(ObjectMapper objectMapper, InventoryApplicationService service) {
        this.objectMapper = objectMapper;
        this.service = service;
    }

    @KafkaListener(topics = "orderflow.inventory-commands.v1", groupId = "inventory-commands-v1")
    void consume(String payload) throws JacksonException {
        service.handleRelease(objectMapper.readValue(payload, InventoryReleaseRequestedEvent.class));
    }
}
