package com.example.demo.messaging.events;

import java.util.UUID;

public record PaymentFailedEvent(String correlationId, UUID paymentId) {}
