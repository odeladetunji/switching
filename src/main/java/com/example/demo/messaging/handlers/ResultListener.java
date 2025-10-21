package com.example.demo.messaging.handlers;

import com.example.demo.config.RabbitConfig;
import com.example.demo.messaging.events.PaymentResultEvent;
import com.example.demo.service.IdempotencyService;
import com.example.demo.service.OrchestratorService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class ResultListener {
    private static final Logger log = LoggerFactory.getLogger(ResultListener.class);
    private final OrchestratorService orchestrator;
    private final IdempotencyService idem;

    public ResultListener(OrchestratorService orchestrator, IdempotencyService idem) {
        this.orchestrator = orchestrator; this.idem = idem;
    }

    @RabbitListener(queues = RabbitConfig.RESULT_Q, containerFactory = "listenerFactory")
    public void onResult(@Payload PaymentResultEvent evt) {
        if (!idem.tryConsume("res-" + evt.correlationId() + ":" + evt.method())) {
            log.info("Duplicate result ignored for {}", evt);
            return;
        }
        orchestrator.onResult(evt);
    }
}
