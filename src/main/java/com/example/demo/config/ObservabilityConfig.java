package com.example.demo.config;

import io.micrometer.common.KeyValue;
import io.micrometer.tracing.Tracer;
import org.slf4j.MDC;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class ObservabilityConfig  implements WebMvcConfigurer {
    private final Tracer tracer;
    public ObservabilityConfig(Tracer tracer) { this.tracer = tracer; }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                var span = tracer.currentSpan();
                if (span != null) {
                    String traceId = span.context().traceId();
                    MDC.put("traceId", traceId);
                }
                return true;
            }
        });
    }
}
