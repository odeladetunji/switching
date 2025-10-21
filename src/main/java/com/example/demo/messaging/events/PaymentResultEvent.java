package com.example.demo.messaging.events;

import com.example.demo.model.PaymentMethod;

import java.util.UUID;

public record PaymentResultEvent(String correlationId, UUID paymentId, PaymentMethod method, boolean success, String failureReason) {}
