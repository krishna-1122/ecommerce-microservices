package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.entity.InventoryItem;
import com.ecommerce.inventory.repository.InventoryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryRepository repository;

    public InventoryController(InventoryRepository repository) {
        this.repository = repository;
    }

    public record StockRequest(String sku, int quantity) {}

    @GetMapping
    public List<InventoryItem> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{sku}")
    public ResponseEntity<InventoryItem> getBySku(@PathVariable String sku) {
        return repository.findById(sku)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/reserve")
    @Transactional
    public ResponseEntity<?> reserveStock(@RequestBody List<StockRequest> items) {
        for (StockRequest req : items) {
            InventoryItem item = repository.findById(req.sku()).orElse(null);
            if (item == null || item.getAvailableQty() < req.quantity()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Insufficient stock for SKU: " + req.sku()));
            }
        }
        for (StockRequest req : items) {
            InventoryItem item = repository.findById(req.sku()).orElseThrow();
            item.setAvailableQty(item.getAvailableQty() - req.quantity());
            item.setReservedQty(item.getReservedQty() + req.quantity());
            item.setUpdatedAt(LocalDateTime.now());
            repository.save(item);
        }
        return ResponseEntity.ok(Map.of("status", "RESERVED"));
    }

    @PostMapping("/confirm")
    @Transactional
    public ResponseEntity<?> confirmDeduction(@RequestBody List<StockRequest> items) {
        for (StockRequest req : items) {
            repository.findById(req.sku()).ifPresent(item -> {
                item.setReservedQty(Math.max(0, item.getReservedQty() - req.quantity()));
                item.setUpdatedAt(LocalDateTime.now());
                repository.save(item);
            });
        }
        return ResponseEntity.ok(Map.of("status", "CONFIRMED"));
    }
}
