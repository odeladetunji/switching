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
public class BankTransferProcessor {
    private static final Logger log = LoggerFactory.getLogger(BankTransferProcessor.class);
    private final RabbitTemplate rabbit;
    public BankTransferProcessor(RabbitTemplate rabbit) { this.rabbit = rabbit; }

    @RabbitListener(queues = RabbitConfig.BANK_Q, containerFactory = "listenerFactory")
    public void handle(@Payload PaymentProcessCommand cmd) {
        boolean success = simulateProvider(cmd);
        var result = new PaymentResultEvent(cmd.correlationId(), cmd.paymentId(), PaymentMethod.BANK_TRANSFER, success, success ? null : "BANK_ERROR");
        rabbit.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.RESULT_Q, result);
        log.info("Bank processed {} -> {}", cmd.paymentId(), success);
    }

    private boolean simulateProvider(PaymentProcessCommand cmd) {
        return false; // also fail to drive to wallet for demo
    }
}
