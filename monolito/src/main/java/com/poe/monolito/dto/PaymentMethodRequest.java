package com.poe.monolito.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PaymentMethodRequest(
    @NotBlank(message = "El alias es obligatorio")
    @Size(max = 80, message = "El alias no puede superar los 80 caracteres")
    String alias,

    @NotBlank(message = "La cuenta o etiqueta es obligatoria")
    @Size(max = 120, message = "La cuenta no puede superar los 120 caracteres")
    String accountLabel,

    Boolean isDefault
) {}
