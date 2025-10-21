package com.example.demo.service;

import com.example.demo.model.PaymentMethod;

import java.util.ArrayList;
import java.util.List;

public class ProcessorFallbackChain {
    private final List<PaymentMethod> chain;
    public ProcessorFallbackChain(List<PaymentMethod> desired) {
        this.chain = new ArrayList<>(desired);
    }
    public PaymentMethod nextAfter(PaymentMethod current) {
        int idx = chain.indexOf(current);
        return (idx >= 0 && idx + 1 < chain.size()) ? chain.get(idx + 1) : null;
    }
    public PaymentMethod first() { return chain.getFirst(); }
}
