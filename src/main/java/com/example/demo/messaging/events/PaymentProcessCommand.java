package com.example.demo.messaging.events;

import com.example.demo.model.PaymentMethod;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentProcessCommand(String correlationId, UUID paymentId, BigDecimal amount, String currency, PaymentMethod method) {
    public static PaymentProcessCommand of(String correlationId, UUID id, BigDecimal amount, String currency, PaymentMethod method) {
        return new PaymentProcessCommand(correlationId, id, amount, currency, method);
    }
}
