package com.example.demo.service;

import com.example.demo.config.RabbitConfig;
import com.example.demo.entity.Payment;
import com.example.demo.messaging.events.PaymentFailedEvent;
import com.example.demo.messaging.events.PaymentInitiatedEvent;
import com.example.demo.messaging.events.PaymentProcessCommand;
import com.example.demo.messaging.events.PaymentResultEvent;
import com.example.demo.model.PaymentMethod;
import com.example.demo.model.PaymentStatus;
import com.example.demo.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
@Service
public class OrchestratorService {
    private static final Logger log = LoggerFactory.getLogger(OrchestratorService.class);
    private final PaymentRepository payments;
    private final RabbitTemplate rabbit;
    private final ProcessorFallbackChain chain;

    public OrchestratorService(PaymentRepository payments, RabbitTemplate rabbit,
                               @Value("${app.methods.order:CREDIT_CARD,BANK_TRANSFER,DIGITAL_WALLET}") List<PaymentMethod> order) {
        this.payments = payments;
        this.rabbit = rabbit;
        this.chain = new ProcessorFallbackChain(order);
    }

    @Transactional
    public UUID createAndStart(String idemKey, String currency, String amount) {
        Payment p = payments.findByIdempotencyKey(idemKey).orElseGet(() -> {
            Payment n = new Payment();
            n.setIdempotencyKey(idemKey);
            n.setCurrency(currency);
            n.setAmount(new java.math.BigDecimal(amount));
            n.setCurrentMethod(chain.first());
            return payments.save(n);
        });

// Publish initiation (idempotent at consumer side)
        PaymentInitiatedEvent evt = PaymentInitiatedEvent.of(p.getId(), p.getIdempotencyKey(), p.getAmount(), p.getCurrency(), p.getCurrentMethod());
        rabbit.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.INITIATE_Q, evt);
        log.info("Published PaymentInitiatedEvent id={} method={}", p.getId(), p.getCurrentMethod());
        return p.getId();
    }

    @Transactional
    public void onResult(PaymentResultEvent result) {
        Payment p = payments.findById(result.paymentId()).orElseThrow();
        if (result.success()) {
            p.setStatus(PaymentStatus.SUCCESS);
            payments.save(p);
            log.info("Payment {} succeeded via {}", p.getId(), result.method());
        } else {
            PaymentMethod next = chain.nextAfter(p.getCurrentMethod());
            if (next == null) {
                p.setStatus(PaymentStatus.FAILED);
                payments.save(p);
                log.warn("Payment {} failed after all methods", p.getId());
                rabbit.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.RESULT_Q, new PaymentFailedEvent(result.correlationId(), p.getId()));
            } else {
                p.setCurrentMethod(next);
                payments.save(p);
                PaymentProcessCommand cmd = PaymentProcessCommand.of(result.correlationId(), p.getId(), p.getAmount(), p.getCurrency(), next);
                rabbit.convertAndSend(RabbitConfig.EXCHANGE, routeFor(next), cmd);
                log.info("Retrying payment {} via {}", p.getId(), next);
            }
        }
    }

    public void startProcessingFor(PaymentInitiatedEvent evt) {
        PaymentProcessCommand cmd = PaymentProcessCommand.of(evt.correlationId(), evt.paymentId(), evt.amount(), evt.currency(), evt.method());
        rabbit.convertAndSend(RabbitConfig.EXCHANGE, routeFor(evt.method()), cmd);
    }

    private String routeFor(PaymentMethod m) {
        return switch (m) {
            case CREDIT_CARD -> RabbitConfig.CC_Q;
            case BANK_TRANSFER -> RabbitConfig.BANK_Q;
            case DIGITAL_WALLET -> RabbitConfig.WALLET_Q;
        };
    }
}