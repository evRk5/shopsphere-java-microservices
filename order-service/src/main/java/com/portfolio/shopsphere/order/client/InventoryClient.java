package com.portfolio.shopsphere.order.client;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class InventoryClient {
    private final RestClient client;

    public InventoryClient(@Qualifier("inventoryRestClient") RestClient inventoryRestClient) {
        this.client = inventoryRestClient;
    }

    public void reserve(UUID orderId, String sku, int quantity) {
        try {
            client.post().uri("/api/inventory/reservations")
                    .body(new InventoryReservationRequest(orderId, sku, quantity))
                    .retrieve().toBodilessEntity();
        } catch (RestClientResponseException exception) {
            int status = exception.getStatusCode().value();
            if (status == 409 || status == 404 || status == 400) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Inventory reservation failed for " + sku + ". Check available stock.");
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Inventory service is unavailable.");
        } catch (ResourceAccessException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Inventory service is unavailable.");
        }
    }

    public void release(UUID orderId, String sku) {
        try {
            client.post().uri("/api/inventory/reservations/{orderId}/{sku}/release", orderId, sku)
                    .retrieve().toBodilessEntity();
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                return; // A reservation was not created, so there is nothing to release.
            }
            throw new IllegalStateException("Could not compensate inventory reservation for " + sku, exception);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not compensate inventory reservation for " + sku, exception);
        }
    }
}
