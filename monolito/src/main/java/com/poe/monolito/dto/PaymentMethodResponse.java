package com.poe.monolito.dto;

import com.poe.monolito.entity.enums.PaymentProvider;

import java.time.LocalDateTime;

public record PaymentMethodResponse(
    Long id,
    Long userId,
    PaymentProvider provider,
    String alias,
    String accountLabel,
    Boolean isDefault,
    LocalDateTime createdAt
) {}
