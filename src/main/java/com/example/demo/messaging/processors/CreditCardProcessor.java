package com.example.demo.messaging.processors;

import com.example.demo.config.RabbitConfig;
import com.example.demo.messaging.events.PaymentProcessCommand;
import com.example.demo.messaging.events.PaymentResultEvent;
import com.example.demo.model.PaymentMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class CreditCardProcessor {
    private static final Logger log = LoggerFactory.getLogger(CreditCardProcessor.class);
    private final RabbitTemplate rabbit;
    public CreditCardProcessor(RabbitTemplate rabbit) { this.rabbit = rabbit; }

    @RabbitListener(queues = RabbitConfig.CC_Q, containerFactory = "listenerFactory")
    public void handle(@Payload PaymentProcessCommand cmd) {
        boolean success = simulateGatewayCall(cmd);
        var result = new PaymentResultEvent(cmd.correlationId(), cmd.paymentId(), PaymentMethod.CREDIT_CARD, success, success ? null : "CC_DECLINED");
        rabbit.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.RESULT_Q, result);
        log.info("CC processed {} -> {}", cmd.paymentId(), success);
    }

    private boolean simulateGatewayCall(PaymentProcessCommand cmd) {
// TODO: integrate real provider (Stripe/Adyen/etc.)
        return false; // force fallback for demo
    }
}
