package com.portfolio.shopsphere.inventory.api;

import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.portfolio.shopsphere.inventory.service.InventoryService;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    @GetMapping
    public List<StockResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{sku}")
    public StockResponse findBySku(@PathVariable String sku) {
        return service.findBySku(sku);
    }

    @PutMapping("/{sku}")
    public StockResponse setStock(@PathVariable String sku, @Valid @RequestBody InventoryRequests.SetStockRequest request) {
        return service.setStock(sku, request.quantity());
    }

    @PostMapping("/reservations")
    public ReservationResponse reserve(@Valid @RequestBody InventoryRequests.ReserveStockRequest request) {
        return service.reserve(request.orderId(), request.sku(), request.quantity());
    }

    @PostMapping("/reservations/{orderId}/{sku}/release")
    public ReservationResponse release(@PathVariable UUID orderId, @PathVariable String sku) {
        return service.release(orderId, sku);
    }

    @GetMapping("/reservations")
    public List<ReservationResponse> findReservations(@RequestParam UUID orderId) {
        return service.findReservations(orderId);
    }
}
