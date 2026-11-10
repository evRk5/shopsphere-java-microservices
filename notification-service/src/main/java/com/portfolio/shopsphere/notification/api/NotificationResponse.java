package com.portfolio.shopsphere.notification.api;

import java.time.Instant;
import java.util.UUID;
import com.portfolio.shopsphere.notification.domain.NotificationRecord;

public record NotificationResponse(
        Long id,
        UUID eventId,
        UUID orderId,
        String recipient,
        String subject,
        String message,
        Instant eventCreatedAt,
        Instant receivedAt
) {
    public static NotificationResponse from(NotificationRecord record) {
        return new NotificationResponse(record.getId(), record.getEventId(), record.getOrderId(),
                record.getRecipient(), record.getSubject(), record.getMessage(),
                record.getEventCreatedAt(), record.getReceivedAt());
    }
}
