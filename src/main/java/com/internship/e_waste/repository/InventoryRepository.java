package com.internship.e_waste.repository;

import com.internship.e_waste.model.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface InventoryRepository extends JpaRepository<InventoryItem, Long> {

    List<InventoryItem> findByWasteType(String wasteType);

    @Query("SELECT i FROM InventoryItem i WHERE i.addedAt BETWEEN :start AND :end")
    List<InventoryItem> findByDateRange(@Param("start") LocalDateTime start,
                                        @Param("end") LocalDateTime end);

    @Query("SELECT COALESCE(SUM(i.weight),0) FROM InventoryItem i")
    Double totalWeight();

    List<InventoryItem> findTop5ByOrderByAddedAtDesc();
}
