package com.portfolio.shopsphere.inventory.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import com.portfolio.shopsphere.inventory.domain.InventoryReservation;
import com.portfolio.shopsphere.inventory.domain.StockItem;
import com.portfolio.shopsphere.inventory.repository.ReservationRepository;
import com.portfolio.shopsphere.inventory.repository.StockRepository;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {
    @Mock
    private StockRepository stocks;
    @Mock
    private ReservationRepository reservations;
    @InjectMocks
    private InventoryService service;

    @Test
    void reservesAvailableStockAndTracksReservedQuantity() {
        UUID orderId = UUID.randomUUID();
        StockItem stock = new StockItem("KB-1001", 10);
        when(stocks.findBySkuForUpdate("KB-1001")).thenReturn(Optional.of(stock));
        when(reservations.findByOrderIdAndSku(orderId, "KB-1001")).thenReturn(Optional.empty());
        when(reservations.save(any(InventoryReservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.reserve(orderId, "KB-1001", 3);

        assertEquals(7, stock.getAvailableQuantity());
        assertEquals(3, stock.getReservedQuantity());
        assertEquals("RESERVED", result.status().name());
        verify(stocks).save(stock);
    }

    @Test
    void rejectsReservationWhenStockIsInsufficient() {
        UUID orderId = UUID.randomUUID();
        StockItem stock = new StockItem("KB-1001", 2);
        when(stocks.findBySkuForUpdate("KB-1001")).thenReturn(Optional.of(stock));
        when(reservations.findByOrderIdAndSku(orderId, "KB-1001")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.reserve(orderId, "KB-1001", 3));

        assertEquals(409, exception.getStatusCode().value());
        assertEquals(2, stock.getAvailableQuantity());
        verify(reservations, never()).save(any(InventoryReservation.class));
    }

    @Test
    void repeatedReservationForSameOrderIsIdempotent() {
        UUID orderId = UUID.randomUUID();
        StockItem stock = new StockItem("KB-1001", 7);
        InventoryReservation existing = new InventoryReservation(orderId, "KB-1001", 3);
        when(stocks.findBySkuForUpdate("KB-1001")).thenReturn(Optional.of(stock));
        when(reservations.findByOrderIdAndSku(orderId, "KB-1001")).thenReturn(Optional.of(existing));

        var result = service.reserve(orderId, "KB-1001", 3);

        assertEquals("RESERVED", result.status().name());
        assertEquals(7, stock.getAvailableQuantity());
        verify(stocks, never()).save(any(StockItem.class));
        verify(reservations, never()).save(any(InventoryReservation.class));
    }
}
