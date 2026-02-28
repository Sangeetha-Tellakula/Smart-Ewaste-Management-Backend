package com.internship.e_waste.controller;

import com.internship.e_waste.dto.AdminPickupDTO;
import com.internship.e_waste.dto.AssignPickupRequest;
import com.internship.e_waste.model.PickupRequest;
import com.internship.e_waste.model.User;
import com.internship.e_waste.repository.PickupRequestRepository;
import com.internship.e_waste.repository.UserRepository;
import com.internship.e_waste.service.AdminPickupService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/admin/pickups") // ✅ CONSISTENT PATH
@RequiredArgsConstructor
public class AdminPickupController {

    private final AdminPickupService adminPickupService;
    private final PickupRequestRepository pickupRequestRepository;
    private final UserRepository userRepo;

    // 1️⃣ GET ALL PICKUPS (ADMIN TABLE)
    @GetMapping
    public Page<AdminPickupDTO> getAll(
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search
    ) {
        PickupRequest.RequestStatus parsedStatus = null;

        if (status != null && !status.equalsIgnoreCase("ALL")) {
            parsedStatus = PickupRequest.RequestStatus.valueOf(status);
        }

        return adminPickupService.getAllRequests(page, size, parsedStatus, search);
    }


    // 2️⃣ SCHEDULE PICKUP + ASSIGN PICKUP PERSON
    @PatchMapping("/{id}/schedule")
    public ResponseEntity<String> schedule(
            @PathVariable Long id,
            @RequestParam LocalDate scheduledDate,
            @RequestParam String scheduledTime,
            @RequestParam Long pickupPersonId
    ) {
        adminPickupService.schedulePickup(id, scheduledDate, scheduledTime, pickupPersonId);
        return ResponseEntity.ok("Pickup scheduled successfully");
    }

    // 3️⃣ UPDATE STATUS (APPROVED / COMPLETED / CANCELLED)
    @PatchMapping("/{id}/status")
    public ResponseEntity<PickupRequest> updateStatus(
            @PathVariable Long id,
            @RequestParam PickupRequest.RequestStatus status
    ) {
        return ResponseEntity.ok(adminPickupService.updateStatus(id, status));
    }

    @GetMapping("/latest")
    public List<AdminPickupDTO> getLatest() {
        return pickupRequestRepository.findTop5ByOrderByCreatedAtDesc()
                .stream()
                .map(AdminPickupDTO::from)
                .toList();
    }

    @PatchMapping("/{id}/assign")
    public AdminPickupDTO assignAndSchedule(
            @PathVariable Long id,
            @RequestParam String scheduledDate,
            @RequestParam String scheduledTime,
            @RequestParam Long pickupPersonId
    ) {
        PickupRequest request = pickupRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pickup not found"));

        User pickupPerson = userRepo.findById(pickupPersonId)
                .orElseThrow(() -> new RuntimeException("Pickup person not found"));

        // ✅ VALIDATIONS
        if (request.getStatus() != PickupRequest.RequestStatus.PENDING) {
            throw new RuntimeException("Only PENDING requests can be assigned");
        }

        request.setScheduledDate(LocalDate.parse(scheduledDate));
        request.setScheduledTime(scheduledTime);
        request.setPickupPerson(pickupPerson);
        request.setStatus(PickupRequest.RequestStatus.ASSIGNED);

        pickupRequestRepository.save(request);
        return AdminPickupDTO.from(request);
    }




}
