package com.portfolio.shopsphere.notification.service;

import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.portfolio.shopsphere.contracts.OrderCreatedEvent;
import com.portfolio.shopsphere.notification.api.NotificationResponse;
import com.portfolio.shopsphere.notification.domain.NotificationRecord;
import com.portfolio.shopsphere.notification.repository.NotificationRepository;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @Transactional
    public void handleOrderCreated(OrderCreatedEvent event) {
        // Kafka is at-least-once: eventId makes processing safe when a message is redelivered.
        if (notifications.existsByEventId(event.eventId())) {
            log.info("Ignoring duplicate OrderCreated event {}", event.eventId());
            return;
        }

        String itemSummary = event.items().stream()
                .map(item -> item.quantity() + " x " + item.productName())
                .collect(java.util.stream.Collectors.joining(", "));
        String message = "Your order " + event.orderId() + " was created. Items: " + itemSummary
                + ". Total: " + event.totalAmount() + ".";
        NotificationRecord notification = new NotificationRecord(event.eventId(), event.orderId(),
                event.customerEmail(), "Your ShopSphere order was created", message, event.createdAt());
        notifications.save(notification);
        log.info("Created notification record {} for order {} and recipient {}",
                event.eventId(), event.orderId(), event.customerEmail());
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> findAll(UUID orderId) {
        List<NotificationRecord> records = orderId == null
                ? notifications.findAllByOrderByReceivedAtDesc()
                : notifications.findAllByOrderIdOrderByReceivedAtDesc(orderId);
        return records.stream().map(NotificationResponse::from).toList();
    }
}
