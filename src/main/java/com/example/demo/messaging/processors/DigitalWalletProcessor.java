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
public class DigitalWalletProcessor {
    private static final Logger log = LoggerFactory.getLogger(DigitalWalletProcessor.class);
    private final RabbitTemplate rabbit;
    public DigitalWalletProcessor(RabbitTemplate rabbit) { this.rabbit = rabbit; }

    @RabbitListener(queues = RabbitConfig.WALLET_Q, containerFactory = "listenerFactory")
    public void handle(@Payload PaymentProcessCommand cmd) {
        boolean success = simulateWallet(cmd);
        var result = new PaymentResultEvent(cmd.correlationId(), cmd.paymentId(), PaymentMethod.DIGITAL_WALLET, success, success ? null : "WALLET_DOWN");
        rabbit.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.RESULT_Q, result);
        log.info("Wallet processed {} -> {}", cmd.paymentId(), success);
    }

    private boolean simulateWallet(PaymentProcessCommand cmd) {
        return true; // succeed here for demo
    }
}
