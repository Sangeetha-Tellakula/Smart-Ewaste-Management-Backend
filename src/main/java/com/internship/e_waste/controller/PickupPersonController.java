package com.internship.e_waste.controller;

import com.internship.e_waste.model.PickupRequest;
import com.internship.e_waste.repository.PickupRequestRepository;
import com.internship.e_waste.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pickup-person")
@RequiredArgsConstructor
public class PickupPersonController {

    private final PickupRequestRepository pickupRepo;
    private final AuthService authService;

    // 1️⃣ View assigned pickups
    @GetMapping("/tasks")
    public List<PickupRequest> myTasks(
            @RequestHeader("Authorization") String token
    ) {
        Long pickupPersonId = authService.getUserIdFromToken(token);
        return pickupRepo.findByPickupPersonIdOrderByScheduledDateAsc(pickupPersonId);
    }

    // 2️⃣ Mark pickup as completed
    @PutMapping("/tasks/{id}/complete")
    public ResponseEntity<?> completePickup(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token
    ) {
        Long pickupPersonId = authService.getUserIdFromToken(token);

        PickupRequest pickup = pickupRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Pickup not found"));

        if (pickup.getPickupPerson() == null ||
                !pickup.getPickupPerson().getId().equals(pickupPersonId)) {
            throw new RuntimeException("Unauthorized");
        }

        // ✅ optional safety
        if (pickup.getStatus() != PickupRequest.RequestStatus.IN_PROGRESS) {
            throw new RuntimeException("Pickup not in ASSIGNED state");
        }

        pickup.setStatus(PickupRequest.RequestStatus.COMPLETED);
        pickupRepo.save(pickup);

        return ResponseEntity.ok(
                Map.of("message", "Pickup completed", "status", "COMPLETED")
        );
    }

    @PutMapping("/tasks/{id}/start")
    public ResponseEntity<?> startPickup(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token
    ) {
        Long pickupPersonId = authService.getUserIdFromToken(token);

        PickupRequest pickup = pickupRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Pickup not found"));

        // Security check
        if (pickup.getPickupPerson() == null ||
                !pickup.getPickupPerson().getId().equals(pickupPersonId)) {
            throw new RuntimeException("Unauthorized");
        }

        // Status validation
        if (pickup.getStatus() != PickupRequest.RequestStatus.ASSIGNED) {
            throw new RuntimeException("Pickup is not in ASSIGNED state");
        }

        pickup.setStatus(PickupRequest.RequestStatus.IN_PROGRESS);
        pickupRepo.save(pickup);

        return ResponseEntity.ok(
                Map.of("message", "Pickup started", "status", "IN_PROGRESS")
        );
    }


}
