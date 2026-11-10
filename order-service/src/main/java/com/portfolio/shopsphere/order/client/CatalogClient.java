package com.portfolio.shopsphere.order.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CatalogClient {
    private final RestClient client;

    public CatalogClient(@Qualifier("catalogRestClient") RestClient catalogRestClient) {
        this.client = catalogRestClient;
    }

    public CatalogProduct findBySku(String sku) {
        try {
            CatalogProduct product = client.get()
                    .uri("/api/products/sku/{sku}", sku)
                    .retrieve()
                    .body(CatalogProduct.class);
            if (product == null || !product.active()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + sku);
            }
            return product;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + sku);
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Catalog service is unavailable.");
        } catch (ResourceAccessException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Catalog service is unavailable.");
        }
    }
}
