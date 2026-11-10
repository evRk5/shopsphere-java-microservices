package com.portfolio.shopsphere.notification.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.portfolio.shopsphere.notification.domain.NotificationRecord;

public interface NotificationRepository extends JpaRepository<NotificationRecord, Long> {
    boolean existsByEventId(UUID eventId);
    List<NotificationRecord> findAllByOrderByReceivedAtDesc();
    List<NotificationRecord> findAllByOrderIdOrderByReceivedAtDesc(UUID orderId);
}
