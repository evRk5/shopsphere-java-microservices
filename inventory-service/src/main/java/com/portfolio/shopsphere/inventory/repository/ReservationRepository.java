package com.portfolio.shopsphere.inventory.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.portfolio.shopsphere.inventory.domain.InventoryReservation;

public interface ReservationRepository extends JpaRepository<InventoryReservation, Long> {
    Optional<InventoryReservation> findByOrderIdAndSku(UUID orderId, String sku);
    List<InventoryReservation> findAllByOrderIdOrderByCreatedAtAsc(UUID orderId);
}
