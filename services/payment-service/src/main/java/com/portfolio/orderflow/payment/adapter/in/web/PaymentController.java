package com.portfolio.orderflow.payment.adapter.in.web;

import com.portfolio.orderflow.payment.application.PaymentApplicationService;
import com.portfolio.orderflow.payment.application.PaymentStore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentApplicationService service;

    public PaymentController(PaymentApplicationService service) {
        this.service = service;
    }

    @PutMapping("/accounts/{customerId}")
    PaymentStore.AccountView setCredit(
            @PathVariable UUID customerId, @Valid @RequestBody SetCreditRequest request) {
        return service.setCredit(customerId, request.availableCredit());
    }

    @GetMapping("/accounts/{customerId}")
    PaymentStore.AccountView findAccount(@PathVariable UUID customerId) {
        return service.findAccount(customerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    @GetMapping("/orders/{orderId}")
    PaymentStore.PaymentView findPayment(@PathVariable UUID orderId) {
        return service.findPayment(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
    }

    record SetCreditRequest(@NotNull @DecimalMin("0.00") BigDecimal availableCredit) {}
}
