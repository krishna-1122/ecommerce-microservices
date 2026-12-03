package com.ecommerce.cart.controller;

import com.ecommerce.cart.entity.Cart;
import com.ecommerce.cart.entity.CartItem;
import com.ecommerce.cart.repository.CartRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartRepository cartRepository;

    public CartController(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    public record AddItemRequest(Long productId, String sku, String productName, int quantity, BigDecimal unitPrice) {}

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            Cart c = new Cart();
            c.setUserId(userId);
            return cartRepository.save(c);
        });
    }

    @GetMapping
    public Cart getCart(@RequestHeader("X-User-Id") Long userId) {
        return getOrCreateCart(userId);
    }

    @PostMapping("/items")
    @Transactional
    public Cart addItem(@RequestHeader("X-User-Id") Long userId, @RequestBody AddItemRequest req) {
        Cart cart = getOrCreateCart(userId);
        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getSku().equals(req.sku()))
                .findFirst()
                .orElse(null);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + req.quantity());
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProductId(req.productId());
            item.setSku(req.sku());
            item.setProductName(req.productName());
            item.setQuantity(req.quantity());
            item.setUnitPrice(req.unitPrice());
            cart.getItems().add(item);
        }
        return cartRepository.save(cart);
    }

    @DeleteMapping("/items/{sku}")
    @Transactional
    public Cart removeItem(@RequestHeader("X-User-Id") Long userId, @PathVariable String sku) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().removeIf(i -> i.getSku().equals(sku));
        return cartRepository.save(cart);
    }

    @DeleteMapping
    @Transactional
    public ResponseEntity<Void> clearCart(@RequestHeader("X-User-Id") Long userId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
        cartRepository.save(cart);
        return ResponseEntity.noContent().build();
    }
}
