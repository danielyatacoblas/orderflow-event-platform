package com.portfolio.orderflow.order.adapter.out.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
class OrderKafkaTopics {

    static final String ORDERS_TOPIC = "orderflow.orders.v1";
    static final String PAYMENT_REQUESTS_TOPIC = "orderflow.payment-requests.v1";
    static final String INVENTORY_COMMANDS_TOPIC = "orderflow.inventory-commands.v1";
    static final String INVENTORY_EVENTS_TOPIC = "orderflow.inventory.v1";
    static final String PAYMENT_EVENTS_TOPIC = "orderflow.payments.v1";
    static final String FULFILLMENT_REQUESTS_TOPIC = "orderflow.fulfillment-requests.v1";
    static final String FULFILLMENT_EVENTS_TOPIC = "orderflow.fulfillment.v1";

    @Bean
    NewTopic ordersTopic() {
        return TopicBuilder.name(ORDERS_TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic paymentRequestsTopic() {
        return TopicBuilder.name(PAYMENT_REQUESTS_TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic inventoryCommandsTopic() {
        return TopicBuilder.name(INVENTORY_COMMANDS_TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic inventoryEventsTopic() {
        return TopicBuilder.name(INVENTORY_EVENTS_TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic paymentEventsTopic() {
        return TopicBuilder.name(PAYMENT_EVENTS_TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic fulfillmentRequestsTopic() {
        return TopicBuilder.name(FULFILLMENT_REQUESTS_TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic fulfillmentEventsTopic() {
        return TopicBuilder.name(FULFILLMENT_EVENTS_TOPIC).partitions(3).replicas(1).build();
    }
}
