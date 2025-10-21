package com.example.demo.repository;



import com.example.demo.entity.Payment;
import com.example.demo.model.PaymentStatus;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    @Cacheable(value = "payments", key = "#idemKey")
    Optional<Payment> findByIdempotencyKey(String idemKey);
    long countByStatus(PaymentStatus status);
}
