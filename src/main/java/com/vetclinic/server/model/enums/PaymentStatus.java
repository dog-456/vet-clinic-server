package com.vetclinic.server.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PaymentStatus {
    UNPAID("Не оплачен"),
    PAID("Оплачен"),
    REFUNDED("Возврат");

    private final String displayName;
}