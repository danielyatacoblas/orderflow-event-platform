package com.portfolio.orderflow.order.application.service;

import com.portfolio.orderflow.order.application.port.in.CreateOrderUseCase;
import com.portfolio.orderflow.order.application.port.in.GetOrderQuery;
import com.portfolio.orderflow.order.application.port.out.OrderRepository;
import com.portfolio.orderflow.order.application.port.out.OutboxEventRepository;
import com.portfolio.orderflow.order.domain.Order;
import com.portfolio.orderflow.order.domain.OrderLine;
import com.portfolio.orderflow.order.domain.OutboxEvent;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderApplicationService implements CreateOrderUseCase, GetOrderQuery {

    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final Clock clock;

    public OrderApplicationService(
            OrderRepository orderRepository, OutboxEventRepository outboxEventRepository, Clock clock) {
        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public CreateResult create(CreateCommand command) {
        Optional<Order> existing = orderRepository.findByIdempotencyKey(command.idempotencyKey());
        if (existing.isPresent()) {
            return new CreateResult(existing.orElseThrow(), false);
        }

        Instant now = clock.instant();
        List<OrderLine> lines = command.lines().stream()
                .map(line -> new OrderLine(UUID.randomUUID(), line.sku(), line.quantity(), line.unitPrice()))
                .toList();
        Order order = Order.create(
                UUID.randomUUID(), command.customerId(), command.idempotencyKey(), lines, now);

        Order saved = orderRepository.save(order);
        outboxEventRepository.append(new OutboxEvent(
                UUID.randomUUID(),
                "Order",
                saved.id(),
                "OrderCreated.v1",
                orderCreatedPayload(saved),
                now));

        return new CreateResult(saved, true);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(UUID orderId) {
        return orderRepository.findById(orderId);
    }

    private static String orderCreatedPayload(Order order) {
        return "{\"orderId\":\"" + order.id()
                + "\",\"customerId\":\"" + order.customerId()
                + "\",\"total\":" + order.total().toPlainString() + "}";
    }
}
