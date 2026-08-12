package com.portfolio.orderflow.fulfillment.adapter.in.messaging;

import com.portfolio.orderflow.contracts.FulfillmentRequestedEvent;
import com.portfolio.orderflow.fulfillment.application.FulfillmentApplicationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
class FulfillmentRequestedConsumer {
    private final ObjectMapper objectMapper;
    private final FulfillmentApplicationService service;

    FulfillmentRequestedConsumer(ObjectMapper objectMapper, FulfillmentApplicationService service) {
        this.objectMapper = objectMapper;
        this.service = service;
    }

    @KafkaListener(topics = "orderflow.fulfillment-requests.v1", groupId = "fulfillment-service-v1")
    void consume(String payload) throws JacksonException {
        service.handle(objectMapper.readValue(payload, FulfillmentRequestedEvent.class));
    }
}
