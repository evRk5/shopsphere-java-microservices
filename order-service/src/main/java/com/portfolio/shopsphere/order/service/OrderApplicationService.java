package com.portfolio.shopsphere.order.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.shopsphere.contracts.OrderCreatedEvent;
import com.portfolio.shopsphere.contracts.OrderItemEvent;
import com.portfolio.shopsphere.order.api.OrderRequests.CreateOrderRequest;
import com.portfolio.shopsphere.order.api.OrderRequests.OrderItemRequest;
import com.portfolio.shopsphere.order.api.OrderResponse;
import com.portfolio.shopsphere.order.client.CatalogClient;
import com.portfolio.shopsphere.order.client.CatalogProduct;
import com.portfolio.shopsphere.order.client.InventoryClient;
import com.portfolio.shopsphere.order.domain.OrderLine;
import com.portfolio.shopsphere.order.domain.PurchaseOrder;
import com.portfolio.shopsphere.order.repository.OrderRepository;

@Service
public class OrderApplicationService {
    private static final Logger log = LoggerFactory.getLogger(OrderApplicationService.class);
    private final CatalogClient catalogClient;
    private final InventoryClient inventoryClient;
    private final OrderWriter orderWriter;
    private final OrderRepository orders;
    private final ObjectMapper objectMapper;

    public OrderApplicationService(CatalogClient catalogClient,
                                   InventoryClient inventoryClient,
                                   OrderWriter orderWriter,
                                   OrderRepository orders,
                                   ObjectMapper objectMapper) {
        this.catalogClient = catalogClient;
        this.inventoryClient = inventoryClient;
        this.orderWriter = orderWriter;
        this.orders = orders;
        this.objectMapper = objectMapper;
    }

    public OrderResponse create(CreateOrderRequest request) {
        Set<String> uniqueSkus = new HashSet<>();
        for (OrderItemRequest item : request.items()) {
            if (!uniqueSkus.add(item.sku().trim().toUpperCase())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "An order cannot contain the same SKU more than once.");
            }
        }

        UUID orderId = UUID.randomUUID();
        List<PreparedLine> preparedLines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        // Fetch authoritative names and prices from the catalog service; never trust client-supplied prices.
        for (OrderItemRequest item : request.items()) {
            CatalogProduct product = catalogClient.findBySku(item.sku().trim());
            BigDecimal lineTotal = product.price().multiply(BigDecimal.valueOf(item.quantity()));
            preparedLines.add(new PreparedLine(product, item.quantity(), lineTotal));
            total = total.add(lineTotal);
        }

        List<PreparedLine> reservedLines = new ArrayList<>();
        try {
            // Reserve stock one SKU at a time. On failure, release every reservation already completed.
            for (PreparedLine line : preparedLines) {
                // Track the attempt first: a network timeout may happen after the inventory service commits.
                reservedLines.add(line);
                inventoryClient.reserve(orderId, line.product().sku(), line.quantity());
            }

            PurchaseOrder order = new PurchaseOrder(orderId, request.customerEmail().trim(), total);
            List<OrderItemEvent> eventItems = new ArrayList<>();
            for (PreparedLine line : preparedLines) {
                order.addItem(new OrderLine(line.product().sku(), line.product().name(), line.quantity(),
                        line.product().price(), line.lineTotal()));
                eventItems.add(new OrderItemEvent(line.product().sku(), line.product().name(), line.quantity(),
                        line.product().price(), line.lineTotal()));
            }

            var event = new OrderCreatedEvent(UUID.randomUUID(), orderId, request.customerEmail().trim(),
                    total, java.time.Instant.now(), eventItems);
            String payload = objectMapper.writeValueAsString(event);
            orderWriter.saveOrderAndEvent(order, event.eventId(), payload);
            return OrderResponse.from(order);
        } catch (JsonProcessingException exception) {
            compensate(orderId, reservedLines);
            throw new IllegalStateException("Could not serialize the order event.", exception);
        } catch (RuntimeException exception) {
            compensate(orderId, reservedLines);
            throw exception;
        }
    }

    public OrderResponse findById(UUID id) {
        PurchaseOrder order = orders.findWithItemsById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found."));
        return OrderResponse.from(order);
    }

    private void compensate(UUID orderId, List<PreparedLine> reservedLines) {
        for (int i = reservedLines.size() - 1; i >= 0; i--) {
            PreparedLine line = reservedLines.get(i);
            try {
                inventoryClient.release(orderId, line.product().sku());
            } catch (RuntimeException compensationFailure) {
                // The original failure remains primary. A failed compensation is visible in service logs.
                log.error("COMPENSATION REQUIRED for order {}, SKU {}: {}", orderId,
                        line.product().sku(), compensationFailure.getMessage(), compensationFailure);
            }
        }
    }

    private record PreparedLine(CatalogProduct product, int quantity, BigDecimal lineTotal) {
    }
}
