package com.ecommerce.order.controller;

import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderItem;
import com.ecommerce.order.repository.OrderRepository;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final RestClient restClient;

    public OrderController(OrderRepository orderRepository, RestClient.Builder restClientBuilder) {
        this.orderRepository = orderRepository;
        this.restClient = restClientBuilder.build();
    }

    public record CheckoutRequest(String shippingAddress) {}
    public record CartItemDto(Long productId, String sku, String productName, int quantity, BigDecimal unitPrice) {}
    public record CartDto(Long id, Long userId, List<CartItemDto> items, BigDecimal totalAmount) {}
    public record StockRequest(String sku, int quantity) {}

    @GetMapping
    public List<Order> myOrders(@RequestHeader("X-User-Id") Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping("/checkout")
    @Transactional
    public ResponseEntity<?> checkout(@RequestHeader("X-User-Id") Long userId,
                                      @RequestBody(required = false) CheckoutRequest req) {
        CartDto cart = restClient.get()
                .uri("http://cart-service/api/cart")
                .header("X-User-Id", String.valueOf(userId))
                .retrieve()
                .body(CartDto.class);

        if (cart == null || cart.items() == null || cart.items().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Cart is empty"));
        }

        List<StockRequest> stockList = cart.items().stream()
                .map(i -> new StockRequest(i.sku(), i.quantity()))
                .toList();

        try {
            restClient.post()
                    .uri("http://inventory-service/api/inventory/reserve")
                    .body(stockList)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Map.of("error", "Insufficient inventory for one or more items"));
        }

        Order order = new Order();
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setUserId(userId);
        order.setShippingAddress(req != null && req.shippingAddress() != null ? req.shippingAddress() : "Default Address");
        order.setTotalAmount(cart.totalAmount());
        order.setStatus("PENDING_PAYMENT");

        for (CartItemDto ci : cart.items()) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProductId(ci.productId());
            oi.setSku(ci.sku());
            oi.setProductName(ci.productName());
            oi.setQuantity(ci.quantity());
            oi.setUnitPrice(ci.unitPrice());
            order.getItems().add(oi);
        }

        order = orderRepository.save(order);

        Map<String, Object> paymentInit = restClient.post()
                .uri("http://payment-service/api/payments/initiate")
                .body(Map.of("orderNumber", order.getOrderNumber(), "userId", userId, "amount", order.getTotalAmount()))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return ResponseEntity.ok(Map.of(
                "order", order,
                "payment", paymentInit != null ? paymentInit : Map.of()
        ));
    }

    @PostMapping("/{orderNumber}/confirm")
    @Transactional
    public ResponseEntity<?> confirmOrder(@PathVariable String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber).map(order -> {
            order.setStatus("CONFIRMED");
            orderRepository.save(order);

            List<StockRequest> stockList = order.getItems().stream()
                    .map(i -> new StockRequest(i.getSku(), i.getQuantity()))
                    .toList();

            restClient.post()
                    .uri("http://inventory-service/api/inventory/confirm")
                    .body(stockList)
                    .retrieve()
                    .toBodilessEntity();

            restClient.delete()
                    .uri("http://cart-service/api/cart")
                    .header("X-User-Id", String.valueOf(order.getUserId()))
                    .retrieve()
                    .toBodilessEntity();

            return ResponseEntity.ok(order);
        }).orElse(ResponseEntity.notFound().build());
    }
}
