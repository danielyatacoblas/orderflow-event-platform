package com.portfolio.orderflow.order.adapter.out.persistence;

import com.portfolio.orderflow.order.application.port.out.OrderRepository;
import com.portfolio.orderflow.order.domain.Order;
import com.portfolio.orderflow.order.domain.OrderLine;
import com.portfolio.orderflow.order.domain.OrderStatus;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaOrderRepositoryAdapter implements OrderRepository {

    private final SpringDataOrderRepository repository;

    JpaOrderRepositoryAdapter(SpringDataOrderRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Order> findById(UUID orderId) {
        return repository.findById(orderId).map(JpaOrderRepositoryAdapter::toDomain);
    }

    @Override
    public Optional<Order> findByIdempotencyKey(String idempotencyKey) {
        return repository.findByIdempotencyKey(idempotencyKey).map(JpaOrderRepositoryAdapter::toDomain);
    }

    @Override
    public Order save(Order order) {
        return toDomain(repository.saveAndFlush(toEntity(order)));
    }

    private static OrderJpaEntity toEntity(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity();
        entity.id = order.id();
        entity.customerId = order.customerId();
        entity.idempotencyKey = order.idempotencyKey();
        entity.status = order.status().name();
        entity.total = order.total();
        entity.createdAt = order.createdAt();
        entity.lines = order.lines().stream().map(line -> {
            OrderLineJpaEntity lineEntity = new OrderLineJpaEntity();
            lineEntity.id = line.id();
            lineEntity.order = entity;
            lineEntity.sku = line.sku();
            lineEntity.quantity = line.quantity();
            lineEntity.unitPrice = line.unitPrice();
            return lineEntity;
        }).toList();
        return entity;
    }

    private static Order toDomain(OrderJpaEntity entity) {
        return Order.rehydrate(
                entity.id,
                entity.customerId,
                entity.idempotencyKey,
                OrderStatus.valueOf(entity.status),
                entity.lines.stream()
                        .map(line -> new OrderLine(line.id, line.sku, line.quantity, line.unitPrice))
                        .toList(),
                entity.createdAt);
    }
}

