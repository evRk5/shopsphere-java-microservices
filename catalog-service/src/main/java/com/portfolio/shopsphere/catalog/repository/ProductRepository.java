package com.portfolio.shopsphere.catalog.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.portfolio.shopsphere.catalog.domain.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findAllByActiveTrueOrderByIdAsc();
    Optional<Product> findBySkuIgnoreCaseAndActiveTrue(String sku);
    boolean existsBySkuIgnoreCase(String sku);
}
