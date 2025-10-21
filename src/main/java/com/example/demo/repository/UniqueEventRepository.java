package com.example.demo.repository;

import com.example.demo.entity.UniqueEvent;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.Optional;
public interface UniqueEventRepository extends JpaRepository<UniqueEvent, Long> {
    Optional<UniqueEvent> findByEventId(String eventId);
}