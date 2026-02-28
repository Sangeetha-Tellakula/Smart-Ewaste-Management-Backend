package com.internship.e_waste.repository;

import com.internship.e_waste.model.PickupRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PickupRequestRepository extends JpaRepository<PickupRequest, Long> {
    List<PickupRequest> findByUserId(Long userId);
    Page<PickupRequest> findByUserId(Long userId, Pageable pageable);
    long countByStatus(PickupRequest.RequestStatus status);
    List<PickupRequest> findTop5ByOrderByCreatedAtDesc();

    Page<PickupRequest> findByStatus(PickupRequest.RequestStatus status, Pageable pageable);

    @Query("SELECT p FROM PickupRequest p WHERE " +
            "LOWER(p.wasteType) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "p.pincode LIKE CONCAT('%', :search, '%')")
    Page<PickupRequest> search(String search, Pageable pageable);

    @Query("SELECT p FROM PickupRequest p WHERE " +
            "p.status = :status AND (LOWER(p.wasteType) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR p.pincode LIKE CONCAT('%', :search, '%'))")
    Page<PickupRequest> findByStatusAndSearch(
            PickupRequest.RequestStatus status,
            String search,
            Pageable pageable
    );


    // For pickup person dashboard
    List<PickupRequest> findByPickupPersonIdOrderByScheduledDateAsc(Long pickupPersonId);

}
