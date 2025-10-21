package com.example.demo.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "payments.exchange";
    public static final String INITIATE_Q = "payments.initiate.q";
    public static final String RESULT_Q = "payments.result.q";
    public static final String CC_Q = "payments.process.cc.q";
    public static final String BANK_Q = "payments.process.bank.q";
    public static final String WALLET_Q = "payments.process.wallet.q";


    public static final String DLX = "payments.dlx";


    @Bean
    DirectExchange paymentsExchange() { return new DirectExchange(EXCHANGE, true, false); }


    @Bean
    DirectExchange deadLetterExchange() { return new DirectExchange(DLX, true, false); }


    private static Queue durableQueue(String name) {
        return QueueBuilder.durable(name)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", name + ".dlq")
                .withArgument("x-message-ttl", 300_000) // 5 minutes TTL (example)
                .build();
    }


    @Bean Queue initiateQueue() { return durableQueue(INITIATE_Q); }
    @Bean Queue resultQueue() { return durableQueue(RESULT_Q); }
    @Bean Queue ccQueue() { return durableQueue(CC_Q); }
    @Bean Queue bankQueue() { return durableQueue(BANK_Q); }
    @Bean Queue walletQueue() { return durableQueue(WALLET_Q); }


    @Bean Queue initiateDlq() { return QueueBuilder.durable(INITIATE_Q + ".dlq").build(); }
    @Bean Queue resultDlq() { return QueueBuilder.durable(RESULT_Q + ".dlq").build(); }
    @Bean Queue ccDlq() { return QueueBuilder.durable(CC_Q + ".dlq").build(); }
    @Bean Queue bankDlq() { return QueueBuilder.durable(BANK_Q + ".dlq").build(); }
    @Bean Queue walletDlq() { return QueueBuilder.durable(WALLET_Q + ".dlq").build(); }


    @Bean Binding bindInitiateQ() { return BindingBuilder.bind(initiateQueue()).to(paymentsExchange()).with(INITIATE_Q); }
    @Bean Binding bindResultQ() { return BindingBuilder.bind(resultQueue()).to(paymentsExchange()).with(RESULT_Q); }
    @Bean Binding bindCcQ() { return BindingBuilder.bind(ccQueue()).to(paymentsExchange()).with(CC_Q); }
    @Bean Binding bindBankQ() { return BindingBuilder.bind(bankQueue()).to(paymentsExchange()).with(BANK_Q); }
    @Bean Binding bindWalletQ() { return BindingBuilder.bind(walletQueue()).to(paymentsExchange()).with(WALLET_Q); }


    @Bean Binding bindInitiateDLQ() { return BindingBuilder.bind(initiateDlq()).to(deadLetterExchange()).with(INITIATE_Q + ".dlq"); }
    @Bean Binding bindResultDLQ() { return BindingBuilder.bind(resultDlq()).to(deadLetterExchange()).with(RESULT_Q + ".dlq"); }
    @Bean Binding bindCcDLQ() { return BindingBuilder.bind(ccDlq()).to(deadLetterExchange()).with(CC_Q + ".dlq"); }
    @Bean Binding bindBankDLQ() { return BindingBuilder.bind(bankDlq()).to(deadLetterExchange()).with(BANK_Q + ".dlq"); }
    @Bean Binding bindWalletDLQ() { return BindingBuilder.bind(walletDlq()).to(deadLetterExchange()).with(WALLET_Q + ".dlq"); }


    @Bean
    Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }


    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory cf, Jackson2JsonMessageConverter mc) {
        RabbitTemplate rt = new RabbitTemplate(cf);
        rt.setMessageConverter(mc);
        rt.setExchange(EXCHANGE);
        return rt;
    }


    @Bean
    SimpleRabbitListenerContainerFactory listenerFactory(ConnectionFactory cf, Jackson2JsonMessageConverter mc,
                                                         @Value("${app.rabbitmq.concurrent-consumers:3}") int conc,
                                                         @Value("${app.rabbitmq.max-concurrent-consumers:10}") int maxConc) {
        SimpleRabbitListenerContainerFactory f = new SimpleRabbitListenerContainerFactory();
        f.setConnectionFactory(cf);
        f.setMessageConverter(mc);
        f.setConcurrentConsumers(conc);
        f.setMaxConcurrentConsumers(maxConc);
        f.setDefaultRequeueRejected(false); // use DLQ instead of endless requeue
        f.setPrefetchCount(25);
        return f;
    }
}
