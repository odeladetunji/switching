package com.example.demo.messaging.events;

import com.example.demo.model.PaymentMethod;

import java.math.BigDecimal;
import java.util.UUID;
public record PaymentInitiatedEvent(String correlationId, UUID paymentId, BigDecimal amount, String currency, PaymentMethod method) {
    public static PaymentInitiatedEvent of(UUID id, String idemKey, BigDecimal amount, String currency, PaymentMethod method) {
        return new PaymentInitiatedEvent(idemKey, id, amount, currency, method);
    }
}
