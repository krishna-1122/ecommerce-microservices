package com.ecommerce.inventory.config;

import com.ecommerce.inventory.entity.InventoryItem;
import com.ecommerce.inventory.repository.InventoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class InventorySeeder {
    @Bean
    CommandLineRunner seedInventory(InventoryRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.saveAll(List.of(
                        new InventoryItem("SKU-LAP-001", 25),
                        new InventoryItem("SKU-AUD-002", 50),
                        new InventoryItem("SKU-KEY-003", 40),
                        new InventoryItem("SKU-WCH-004", 60),
                        new InventoryItem("SKU-MON-005", 15),
                        new InventoryItem("SKU-BAG-006", 80)
                ));
            }
        };
    }
}
