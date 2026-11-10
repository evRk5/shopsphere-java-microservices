package com.portfolio.shopsphere.notification.messaging;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.portfolio.shopsphere.contracts.OrderCreatedEvent;
import com.portfolio.shopsphere.notification.service.NotificationService;

@Component
public class OrderEventListener {
    private final NotificationService notifications;

    public OrderEventListener(NotificationService notifications) {
        this.notifications = notifications;
    }

    @KafkaListener(topics = "${app.kafka.topics.order-created}")
    public void onOrderCreated(OrderCreatedEvent event) {
        notifications.handleOrderCreated(event);
    }
}
