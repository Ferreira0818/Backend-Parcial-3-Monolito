package com.poe.monolito.controller;

import com.poe.monolito.dto.PaymentMethodRequest;
import com.poe.monolito.dto.PaymentMethodResponse;
import com.poe.monolito.service.PaymentMethodService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payment-methods")
@RequiredArgsConstructor
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PaymentMethodResponse>> getUserPaymentMethods(@PathVariable Long userId) {
        return ResponseEntity.ok(paymentMethodService.getUserPaymentMethods(userId));
    }

    @PostMapping("/user/{userId}")
    public ResponseEntity<PaymentMethodResponse> createPaymentMethod(
            @PathVariable Long userId,
            @Valid @RequestBody PaymentMethodRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentMethodService.createPaymentMethod(userId, request));
    }

    @PatchMapping("/user/{userId}/{methodId}/default")
    public ResponseEntity<PaymentMethodResponse> setDefault(
            @PathVariable Long userId,
            @PathVariable Long methodId) {
        return ResponseEntity.ok(paymentMethodService.setDefaultPaymentMethod(userId, methodId));
    }

    @DeleteMapping("/user/{userId}/{methodId}")
    public ResponseEntity<Map<String, String>> deletePaymentMethod(
            @PathVariable Long userId,
            @PathVariable Long methodId) {
        paymentMethodService.deletePaymentMethod(userId, methodId);
        return ResponseEntity.ok(Map.of("message", "Método de pago eliminado correctamente"));
    }
}
