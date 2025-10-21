package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;

import java.util.Map;

@Configuration
@EnableRetry
public class RetryConfig {
    @Bean
    public RetryTemplate retryTemplate() {
        RetryTemplate rt = new RetryTemplate();
        SimpleRetryPolicy p = new SimpleRetryPolicy(3, Map.of(Exception.class, true));
        ExponentialBackOffPolicy b = new ExponentialBackOffPolicy();
        b.setInitialInterval(500);
        b.setMultiplier(2.0);
        b.setMaxInterval(5_000);
        rt.setRetryPolicy(p);
        rt.setBackOffPolicy(b);
        return rt;
    }
}
