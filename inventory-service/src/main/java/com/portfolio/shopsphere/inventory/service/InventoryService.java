package com.portfolio.shopsphere.inventory.service;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.portfolio.shopsphere.inventory.api.ReservationResponse;
import com.portfolio.shopsphere.inventory.api.StockResponse;
import com.portfolio.shopsphere.inventory.domain.InventoryReservation;
import com.portfolio.shopsphere.inventory.domain.StockItem;
import com.portfolio.shopsphere.inventory.repository.ReservationRepository;
import com.portfolio.shopsphere.inventory.repository.StockRepository;

@Service
public class InventoryService {
    private final StockRepository stocks;
    private final ReservationRepository reservations;

    public InventoryService(StockRepository stocks, ReservationRepository reservations) {
        this.stocks = stocks;
        this.reservations = reservations;
    }

    @Transactional(readOnly = true)
    public List<StockResponse> findAll() {
        return stocks.findAll().stream().map(StockResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public StockResponse findBySku(String sku) {
        return StockResponse.from(stocks.findBySkuIgnoreCase(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stock item not found.")));
    }

    @Transactional
    public StockResponse setStock(String sku, int quantity) {
        if (quantity < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock quantity cannot be negative.");
        }
        StockItem item = stocks.findBySkuForUpdate(sku).orElseGet(() -> new StockItem(sku.toUpperCase(), 0));
        try {
            item.setAvailableQuantity(quantity);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
        return StockResponse.from(stocks.save(item));
    }

    @Transactional
    public ReservationResponse reserve(UUID orderId, String sku, int quantity) {
        if (quantity < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reservation quantity must be at least 1.");
        }
        // Lock the stock row before checking the reservation to serialize repeated/concurrent requests for a SKU.
        StockItem stock = stocks.findBySkuForUpdate(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stock item not found for SKU " + sku));

        var existing = reservations.findByOrderIdAndSku(orderId, sku);
        if (existing.isPresent()) {
            InventoryReservation previous = existing.get();
            if (previous.getQuantity() != quantity) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "This order already has a reservation for the SKU with a different quantity.");
            }
            if (previous.getStatus().name().equals("RELEASED")) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "A released reservation cannot be reused. Create a new order.");
            }
            return ReservationResponse.from(previous);
        }

        if (stock.getAvailableQuantity() < quantity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock for SKU " + sku + ".");
        }
        stock.reserve(quantity);
        stocks.save(stock);
        InventoryReservation reservation = reservations.save(new InventoryReservation(orderId, stock.getSku(), quantity));
        return ReservationResponse.from(reservation);
    }

    @Transactional
    public ReservationResponse release(UUID orderId, String sku) {
        StockItem stock = stocks.findBySkuForUpdate(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stock item not found for SKU " + sku));
        InventoryReservation reservation = reservations.findByOrderIdAndSku(orderId, sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found."));
        if (reservation.getStatus().name().equals("RELEASED")) {
            return ReservationResponse.from(reservation);
        }
        stock.release(reservation.getQuantity());
        reservation.release();
        stocks.save(stock);
        reservations.save(reservation);
        return ReservationResponse.from(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> findReservations(UUID orderId) {
        return reservations.findAllByOrderIdOrderByCreatedAtAsc(orderId).stream()
                .map(ReservationResponse::from).toList();
    }
}
