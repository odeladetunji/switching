package com.example.demo.messaging.handlers;

import com.example.demo.config.RabbitConfig;
import com.example.demo.messaging.events.PaymentInitiatedEvent;
import com.example.demo.service.IdempotencyService;
import com.example.demo.service.OrchestratorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class OrchestratorListener {
    private static final Logger log = LoggerFactory.getLogger(OrchestratorListener.class);
    private final OrchestratorService orchestrator;
    private final IdempotencyService idem;

    public OrchestratorListener(OrchestratorService orchestrator, IdempotencyService idem) {
        this.orchestrator = orchestrator; this.idem = idem;
    }

    @RabbitListener(queues = RabbitConfig.INITIATE_Q, containerFactory = "listenerFactory")
    public void onInitiated(@Payload PaymentInitiatedEvent evt) {
        if (!idem.tryConsume("init-" + evt.correlationId())) {
            log.info("Duplicate initiation ignored for correlation {}", evt.correlationId());
            return;
        }
        orchestrator.startProcessingFor(evt);
    }
}
