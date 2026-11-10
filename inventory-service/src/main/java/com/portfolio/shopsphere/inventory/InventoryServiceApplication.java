package com.portfolio.shopsphere.inventory;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import com.portfolio.shopsphere.inventory.domain.StockItem;
import com.portfolio.shopsphere.inventory.repository.StockRepository;

@SpringBootApplication
public class InventoryServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedInventory(StockRepository stocks) {
        return args -> {
            seed(stocks, "KB-1001", 100);
            seed(stocks, "MS-2001", 150);
            seed(stocks, "HD-3001", 75);
        };
    }

    private static void seed(StockRepository stocks, String sku, int quantity) {
        if (stocks.findBySkuIgnoreCase(sku).isEmpty()) {
            stocks.save(new StockItem(sku, quantity));
        }
    }
}
