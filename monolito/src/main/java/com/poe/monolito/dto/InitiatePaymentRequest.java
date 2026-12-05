package com.poe.monolito.dto;

import jakarta.validation.constraints.NotNull;

public record InitiatePaymentRequest(
    @NotNull(message = "El userId es obligatorio")
    Long userId,

    @NotNull(message = "El orderId es obligatorio")
    Long orderId,

    Long paymentMethodId
) {}
