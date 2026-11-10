package com.portfolio.shopsphere.notification.domain;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "notifications", uniqueConstraints =
        @UniqueConstraint(name = "uk_notifications_event_id", columnNames = "event_id"))
public class NotificationRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(nullable = false, length = 254)
    private String recipient;

    @Column(nullable = false, length = 160)
    private String subject;

    @Column(nullable = false, columnDefinition = "text")
    private String message;

    @Column(nullable = false, updatable = false)
    private Instant eventCreatedAt;

    @Column(nullable = false, updatable = false)
    private Instant receivedAt;

    protected NotificationRecord() {
    }

    public NotificationRecord(UUID eventId, UUID orderId, String recipient, String subject,
                              String message, Instant eventCreatedAt) {
        this.eventId = eventId;
        this.orderId = orderId;
        this.recipient = recipient;
        this.subject = subject;
        this.message = message;
        this.eventCreatedAt = eventCreatedAt;
        this.receivedAt = Instant.now();
    }

    public Long getId() { return id; }
    public UUID getEventId() { return eventId; }
    public UUID getOrderId() { return orderId; }
    public String getRecipient() { return recipient; }
    public String getSubject() { return subject; }
    public String getMessage() { return message; }
    public Instant getEventCreatedAt() { return eventCreatedAt; }
    public Instant getReceivedAt() { return receivedAt; }
}
