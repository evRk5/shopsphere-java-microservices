package com.portfolio.shopsphere.inventory.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import com.portfolio.shopsphere.inventory.domain.StockItem;

public interface StockRepository extends JpaRepository<StockItem, Long> {
    Optional<StockItem> findBySkuIgnoreCase(String sku);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StockItem s where lower(s.sku) = lower(:sku)")
    Optional<StockItem> findBySkuForUpdate(@Param("sku") String sku);
}
