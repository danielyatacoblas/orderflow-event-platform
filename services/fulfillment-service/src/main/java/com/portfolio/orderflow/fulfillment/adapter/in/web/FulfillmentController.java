package com.portfolio.orderflow.fulfillment.adapter.in.web;

import com.portfolio.orderflow.fulfillment.application.FulfillmentApplicationService;
import com.portfolio.orderflow.fulfillment.application.FulfillmentStore;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/fulfillments")
public class FulfillmentController {
    private final FulfillmentApplicationService service;

    public FulfillmentController(FulfillmentApplicationService service) {
        this.service = service;
    }

    @GetMapping("/orders/{orderId}")
    FulfillmentStore.FulfillmentView findByOrderId(@PathVariable UUID orderId) {
        return service.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Fulfillment not found"));
    }
}
