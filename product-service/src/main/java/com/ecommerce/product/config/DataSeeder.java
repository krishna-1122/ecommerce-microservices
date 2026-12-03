package com.ecommerce.product.config;

import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedProducts(ProductRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.saveAll(List.of(
                        new Product("SKU-LAP-001", "ProBook X14 Laptop", "14-inch Ultrabook, 16GB RAM, 512GB NVMe SSD", new BigDecimal("64999.00"), "Electronics", "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=600"),
                        new Product("SKU-AUD-002", "NoiseCancel Pro Headphones", "Wireless ANC over-ear headphones with 40hr battery", new BigDecimal("8999.00"), "Audio", "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600"),
                        new Product("SKU-KEY-003", "MechKey 75% Keyboard", "Hot-swappable mechanical keyboard with tactile switches", new BigDecimal("5499.00"), "Accessories", "https://images.unsplash.com/photo-1511467687858-23d96c32e4ae?w=600"),
                        new Product("SKU-WCH-004", "PulseFit Smart Watch", "AMOLED display, GPS, heart-rate & SpO2 tracker", new BigDecimal("4299.00"), "Wearables", "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600"),
                        new Product("SKU-MON-005", "UltraView 27-inch 4K Monitor", "IPS USB-C display with 99% sRGB color accuracy", new BigDecimal("24999.00"), "Electronics", "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?w=600"),
                        new Product("SKU-BAG-006", "Commuter Tech Backpack", "Water-resistant 16-inch laptop backpack with USB port", new BigDecimal("2499.00"), "Accessories", "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600")
                ));
            }
        };
    }
}
