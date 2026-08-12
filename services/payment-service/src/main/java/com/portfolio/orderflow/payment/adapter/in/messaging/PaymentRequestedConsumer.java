package com.portfolio.orderflow.payment.adapter.in.messaging;

import com.portfolio.orderflow.contracts.PaymentRequestedEvent;
import com.portfolio.orderflow.payment.application.PaymentApplicationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
class PaymentRequestedConsumer {
    private final ObjectMapper objectMapper;
    private final PaymentApplicationService service;

    PaymentRequestedConsumer(ObjectMapper objectMapper, PaymentApplicationService service) {
        this.objectMapper = objectMapper;
        this.service = service;
    }

    @KafkaListener(topics = "orderflow.payment-requests.v1", groupId = "payment-service-v1")
    void consume(String payload) throws JacksonException {
        service.handle(objectMapper.readValue(payload, PaymentRequestedEvent.class));
    }
}
