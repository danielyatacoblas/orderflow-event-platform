package com.portfolio.orderflow.inventory.adapter.in.web;

import com.portfolio.orderflow.inventory.application.InventoryApplicationService;
import com.portfolio.orderflow.inventory.application.InventoryStore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryApplicationService service;

    public InventoryController(InventoryApplicationService service) {
        this.service = service;
    }

    @PutMapping("/{sku}")
    @ResponseStatus(HttpStatus.OK)
    InventoryStore.StockView setStock(
            @PathVariable String sku, @Valid @RequestBody SetStockRequest request) {
        return service.setStock(sku, request.available());
    }

    @GetMapping("/{sku}")
    InventoryStore.StockView findStock(@PathVariable String sku) {
        return service.findStock(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "SKU not found"));
    }

    record SetStockRequest(@NotNull @Min(0) Integer available) {}
}
