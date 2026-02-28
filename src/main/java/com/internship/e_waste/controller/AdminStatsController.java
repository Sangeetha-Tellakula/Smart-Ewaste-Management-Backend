package com.internship.e_waste.controller;

import com.internship.e_waste.model.PickupRequest;
import com.internship.e_waste.repository.PickupRequestRepository;
import com.internship.e_waste.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {

    private final PickupRequestRepository pickupRepo;
    private final InventoryRepository inventoryRepo;

    @GetMapping
    public ResponseEntity<?> stats() {

        long totalPickups = pickupRepo.count();

        long pending = pickupRepo.countByStatus(PickupRequest.RequestStatus.PENDING);
        long approved = pickupRepo.countByStatus(PickupRequest.RequestStatus.ASSIGNED);
        long rejected = pickupRepo.countByStatus(PickupRequest.RequestStatus.REJECTED);
        long cancelled = pickupRepo.countByStatus(PickupRequest.RequestStatus.CANCELLED);
        long completed = pickupRepo.countByStatus(PickupRequest.RequestStatus.COMPLETED);

        double totalWeight = inventoryRepo.findAll()
                .stream()
                .mapToDouble(i -> i.getWeight())
                .sum();

        return ResponseEntity.ok(
                new Object() {
                    public final long total = totalPickups;
                    public final long pendingCount = pending;
                    public final long approvedCount = approved;
                    public final long rejectedCount = rejected;
                    public final long cancelledCount = cancelled;
                    public final long completedCount = completed;
                    public final double inventoryWeight = totalWeight;
                }
        );
    }

}
