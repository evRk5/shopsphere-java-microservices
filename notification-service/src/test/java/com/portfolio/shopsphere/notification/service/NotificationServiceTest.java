package com.portfolio.shopsphere.notification.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.portfolio.shopsphere.contracts.OrderCreatedEvent;
import com.portfolio.shopsphere.contracts.OrderItemEvent;
import com.portfolio.shopsphere.notification.domain.NotificationRecord;
import com.portfolio.shopsphere.notification.repository.NotificationRepository;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {
    @Mock
    private NotificationRepository notifications;
    @InjectMocks
    private NotificationService service;

    @Test
    void persistsNotificationForNewOrderEvent() {
        UUID eventId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        OrderCreatedEvent event = new OrderCreatedEvent(eventId, orderId, "demo@example.com",
                new BigDecimal("119.97"), Instant.now(),
                List.of(new OrderItemEvent("MS-2001", "Wireless Mouse", 3,
                        new BigDecimal("39.99"), new BigDecimal("119.97"))));
        when(notifications.existsByEventId(eventId)).thenReturn(false);

        service.handleOrderCreated(event);

        verify(notifications).save(any(NotificationRecord.class));
    }

    @Test
    void ignoresDuplicateEventId() {
        UUID eventId = UUID.randomUUID();
        OrderCreatedEvent event = new OrderCreatedEvent(eventId, UUID.randomUUID(), "demo@example.com",
                BigDecimal.TEN, Instant.now(), List.of());
        when(notifications.existsByEventId(eventId)).thenReturn(true);

        service.handleOrderCreated(event);

        verify(notifications, never()).save(any(NotificationRecord.class));
    }
}
