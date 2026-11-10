package com.portfolio.shopsphere.catalog.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import com.portfolio.shopsphere.catalog.api.ProductRequests.CreateProductRequest;
import com.portfolio.shopsphere.catalog.domain.Product;
import com.portfolio.shopsphere.catalog.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    private ProductRepository products;

    @InjectMocks
    private ProductService service;

    @Test
    void createsProductWhenSkuIsAvailable() {
        when(products.existsBySkuIgnoreCase("KB-100")).thenReturn(false);
        when(products.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product created = service.create(new CreateProductRequest(
                "KB-100", "Mechanical Keyboard", "Hot-swappable keyboard", new BigDecimal("79.90")));

        assertEquals("KB-100", created.getSku());
        assertEquals(new BigDecimal("79.90"), created.getPrice());
        verify(products).save(any(Product.class));
    }

    @Test
    void rejectsDuplicateSku() {
        when(products.existsBySkuIgnoreCase("KB-100")).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.create(new CreateProductRequest(
                        "KB-100", "Keyboard", null, new BigDecimal("79.90"))));

        assertEquals(409, exception.getStatusCode().value());
        verify(products, never()).save(any(Product.class));
    }
}
