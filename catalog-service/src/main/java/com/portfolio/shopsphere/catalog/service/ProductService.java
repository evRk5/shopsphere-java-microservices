package com.portfolio.shopsphere.catalog.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.portfolio.shopsphere.catalog.api.ProductRequests.CreateProductRequest;
import com.portfolio.shopsphere.catalog.api.ProductRequests.UpdateProductRequest;
import com.portfolio.shopsphere.catalog.domain.Product;
import com.portfolio.shopsphere.catalog.repository.ProductRepository;

@Service
@Transactional
public class ProductService {
    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return products.findAllByActiveTrueOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        Product product = products.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));
        if (!product.isActive()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found.");
        }
        return product;
    }

    @Transactional(readOnly = true)
    public Product findBySku(String sku) {
        return products.findBySkuIgnoreCaseAndActiveTrue(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));
    }

    public Product create(CreateProductRequest request) {
        if (products.existsBySkuIgnoreCase(request.sku().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A product with this SKU already exists.");
        }
        return products.save(new Product(request.sku().trim(), request.name().trim(),
                request.description(), request.price()));
    }

    public Product update(Long id, UpdateProductRequest request) {
        Product product = findById(id);
        product.update(request.name().trim(), request.description(), request.price());
        return products.save(product);
    }

    public void deactivate(Long id) {
        Product product = findById(id);
        product.deactivate();
        products.save(product);
    }
}
