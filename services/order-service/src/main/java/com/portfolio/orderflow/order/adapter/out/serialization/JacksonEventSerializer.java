package com.portfolio.orderflow.order.adapter.out.serialization;

import com.portfolio.orderflow.order.application.port.out.EventSerializer;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
class JacksonEventSerializer implements EventSerializer {

    private final ObjectMapper objectMapper;

    JacksonEventSerializer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String serialize(Object event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JacksonException exception) {
            throw new IllegalStateException("Could not serialize domain event", exception);
        }
    }
}
