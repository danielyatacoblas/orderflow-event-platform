package com.portfolio.orderflow.order.adapter.in.web;

import com.portfolio.orderflow.order.application.port.in.CreateOrderUseCase;
import com.portfolio.orderflow.order.application.port.in.GetOrderQuery;
import com.portfolio.orderflow.order.domain.Order;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderQuery getOrderQuery;

    public OrderController(CreateOrderUseCase createOrderUseCase, GetOrderQuery getOrderQuery) {
        this.createOrderUseCase = createOrderUseCase;
        this.getOrderQuery = getOrderQuery;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(
            @RequestHeader("Idempotency-Key") @NotBlank String idempotencyKey,
            @Valid @RequestBody CreateOrderRequest request) {
        var command = new CreateOrderUseCase.CreateCommand(
                request.customerId(),
                idempotencyKey,
                request.lines().stream()
                        .map(line -> new CreateOrderUseCase.CreateCommand.Line(
                                line.sku(), line.quantity(), line.unitPrice()))
                        .toList());

        var result = createOrderUseCase.create(command);
        OrderResponse body = OrderResponse.from(result.order());
        if (result.created()) {
            return ResponseEntity.created(URI.create("/api/v1/orders/" + result.order().id())).body(body);
        }
        return ResponseEntity.ok(body);
    }

    @GetMapping("/{orderId}")
    public OrderResponse findById(@PathVariable UUID orderId) {
        return getOrderQuery
                .findById(orderId)
                .map(OrderResponse::from)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    public record CreateOrderRequest(
            @NotNull UUID customerId, @NotEmpty List<@Valid CreateOrderLineRequest> lines) {}

    public record CreateOrderLineRequest(
            @NotBlank String sku,
            @Min(1) int quantity,
            @NotNull @DecimalMin(value = "0.00") BigDecimal unitPrice) {}

    public record OrderResponse(
            UUID id,
            UUID customerId,
            String status,
            BigDecimal total,
            List<OrderLineResponse> lines,
            java.time.Instant createdAt) {

        static OrderResponse from(Order order) {
            return new OrderResponse(
                    order.id(),
                    order.customerId(),
                    order.status().name(),
                    order.total(),
                    order.lines().stream()
                            .map(line -> new OrderLineResponse(
                                    line.id(), line.sku(), line.quantity(), line.unitPrice(), line.subtotal()))
                            .toList(),
                    order.createdAt());
        }
    }

    public record OrderLineResponse(
            UUID id, String sku, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {}
}
