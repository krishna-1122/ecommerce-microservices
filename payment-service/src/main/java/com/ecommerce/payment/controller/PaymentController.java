package com.ecommerce.payment.controller;

import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final RestClient restClient;

    @Value("${payment.gateway.razorpay-key-id}")
    private String razorpayKeyId;

    public PaymentController(PaymentRepository paymentRepository, RestClient.Builder restClientBuilder) {
        this.paymentRepository = paymentRepository;
        this.restClient = restClientBuilder.build();
    }

    public record InitiateRequest(String orderNumber, Long userId, BigDecimal amount) {}
    public record VerifyRequest(String orderNumber, String gatewayPaymentId) {}

    @PostMapping("/initiate")
    @Transactional
    public Payment initiate(@RequestBody InitiateRequest req) {
        Payment payment = paymentRepository.findByOrderNumber(req.orderNumber()).orElseGet(Payment::new);
        payment.setOrderNumber(req.orderNumber());
        payment.setUserId(req.userId());
        payment.setAmount(req.amount());
        payment.setGatewayOrderId("gw_ord_" + UUID.randomUUID().toString().substring(0, 10));
        payment.setStatus("INITIATED");
        return paymentRepository.save(payment);
    }

    @PostMapping("/verify")
    @Transactional
    public ResponseEntity<?> verifyPayment(@RequestBody VerifyRequest req) {
        return paymentRepository.findByOrderNumber(req.orderNumber()).map(payment -> {
            payment.setGatewayPaymentId(
                    req.gatewayPaymentId() != null ? req.gatewayPaymentId() : "pay_" + UUID.randomUUID().toString().substring(0, 10)
            );
            payment.setStatus("SUCCESS");
            paymentRepository.save(payment);

            restClient.post()
                    .uri("http://order-service/api/orders/" + req.orderNumber() + "/confirm")
                    .retrieve()
                    .toBodilessEntity();

            return ResponseEntity.ok(Map.of(
                    "status", "SUCCESS",
                    "orderNumber", payment.getOrderNumber(),
                    "gatewayPaymentId", payment.getGatewayPaymentId(),
                    "amount", payment.getAmount()
            ));
        }).orElse(ResponseEntity.notFound().build());
    }
}
