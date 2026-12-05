package com.poe.monolito.dto;

import com.poe.monolito.entity.enums.PaymentProvider;
import com.poe.monolito.entity.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
    Long id,
    Long orderId,
    String orderNumber,
    Long userId,
    Long paymentMethodId,
    PaymentProvider provider,
    BigDecimal amount,
    PaymentStatus status,
    String redirectUrl,
    LocalDateTime createdAt,
    LocalDateTime completedAt
) {}
