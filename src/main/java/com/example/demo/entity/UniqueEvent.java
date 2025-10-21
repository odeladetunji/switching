package com.example.demo.entity;
import jakarta.persistence.*;
import java.time.Instant;


@Entity
@Table(name = "unique_events", indexes = @Index(name = "idx_unique_event", columnList = "eventId", unique = true))
public class UniqueEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String eventId; // correlation or message-id for idempotency
    private Instant processedAt = Instant.now();


    public UniqueEvent() {}
    public UniqueEvent(String eventId) { this.eventId = eventId; }
    public String getEventId() { return eventId; }
}
