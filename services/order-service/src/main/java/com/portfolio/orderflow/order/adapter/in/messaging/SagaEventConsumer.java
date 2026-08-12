package com.portfolio.orderflow.order.adapter.in.messaging;

import com.portfolio.orderflow.contracts.InventoryRejectedEvent;
import com.portfolio.orderflow.contracts.FulfillmentCompletedEvent;
import com.portfolio.orderflow.contracts.InventoryReservedEvent;
import com.portfolio.orderflow.contracts.PaymentAuthorizedEvent;
import com.portfolio.orderflow.contracts.PaymentRejectedEvent;
import com.portfolio.orderflow.order.application.service.OrderSagaService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
class SagaEventConsumer {
    private final ObjectMapper objectMapper;
    private final OrderSagaService saga;

    SagaEventConsumer(ObjectMapper objectMapper, OrderSagaService saga) {
        this.objectMapper = objectMapper;
        this.saga = saga;
    }

    @KafkaListener(topics = "orderflow.inventory.v1", groupId = "order-saga-inventory-v1")
    void consumeInventory(String payload) throws JacksonException {
        if (payload.contains("\"reservationId\"")) {
            saga.onInventoryReserved(objectMapper.readValue(payload, InventoryReservedEvent.class));
        } else {
            saga.onInventoryRejected(objectMapper.readValue(payload, InventoryRejectedEvent.class));
        }
    }

    @KafkaListener(topics = "orderflow.payments.v1", groupId = "order-saga-payment-v1")
    void consumePayment(String payload) throws JacksonException {
        if (payload.contains("\"paymentId\"")) {
            saga.onPaymentAuthorized(objectMapper.readValue(payload, PaymentAuthorizedEvent.class));
        } else {
            saga.onPaymentRejected(objectMapper.readValue(payload, PaymentRejectedEvent.class));
        }
    }

    @KafkaListener(topics = "orderflow.fulfillment.v1", groupId = "order-saga-fulfillment-v1")
    void consumeFulfillment(String payload) throws JacksonException {
        saga.onFulfillmentCompleted(
                objectMapper.readValue(payload, FulfillmentCompletedEvent.class));
    }
}
