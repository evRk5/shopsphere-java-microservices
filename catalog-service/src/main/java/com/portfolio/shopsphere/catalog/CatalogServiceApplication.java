package com.portfolio.shopsphere.catalog;

import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import com.portfolio.shopsphere.catalog.domain.Product;
import com.portfolio.shopsphere.catalog.repository.ProductRepository;

@SpringBootApplication
public class CatalogServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CatalogServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedCatalog(ProductRepository products) {
        return args -> {
            seed(products, "KB-1001", "Mechanical Keyboard", "Hot-swappable mechanical keyboard", "79.99");
            seed(products, "MS-2001", "Wireless Mouse", "Ergonomic wireless mouse", "39.99");
            seed(products, "HD-3001", "USB-C Hub", "Seven-port USB-C hub", "29.99");
        };
    }

    private static void seed(ProductRepository products, String sku, String name, String description, String price) {
        if (!products.existsBySkuIgnoreCase(sku)) {
            products.save(new Product(sku, name, description, new BigDecimal(price)));
        }
    }
}
