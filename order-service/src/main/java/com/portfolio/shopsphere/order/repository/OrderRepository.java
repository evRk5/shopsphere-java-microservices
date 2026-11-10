package com.portfolio.shopsphere.order.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.portfolio.shopsphere.order.domain.PurchaseOrder;

public interface OrderRepository extends JpaRepository<PurchaseOrder, UUID> {
    @EntityGraph(attributePaths = "items")
    java.util.Optional<PurchaseOrder> findWithItemsById(UUID id);
}
