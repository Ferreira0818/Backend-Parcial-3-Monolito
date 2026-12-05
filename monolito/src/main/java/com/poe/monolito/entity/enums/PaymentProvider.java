package com.poe.monolito.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PaymentProvider {
    PAYPAL("https://www.paypal.com/signin");

    private final String redirectUrl;
}
