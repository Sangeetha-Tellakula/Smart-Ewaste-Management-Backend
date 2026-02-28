package com.internship.e_waste.service;

import com.internship.e_waste.dto.AdminPickupDTO;
import com.internship.e_waste.model.InventoryItem;
import com.internship.e_waste.model.Notification;
import com.internship.e_waste.model.PickupRequest;
import com.internship.e_waste.model.User;
import com.internship.e_waste.repository.InventoryRepository;
import com.internship.e_waste.repository.PickupRequestRepository;
import com.internship.e_waste.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminPickupService {

    private final PickupRequestRepository repo;
    private final InventoryRepository inventoryRepo;
    private final NotificationService notificationService;
    private final UserRepository userRepo;
    private final PickupRequestRepository pickupRepo;


    public Page<AdminPickupDTO> getAllRequests(
            int page,
            int size,
            PickupRequest.RequestStatus status,
            String search
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<PickupRequest> result;

        if (status != null && search != null && !search.isBlank()) {
            result = repo.findByStatusAndSearch(status, search, pageable);
        } else if (status != null) {
            result = repo.findByStatus(status, pageable);
        } else if (search != null && !search.isBlank()) {
            result = repo.search(search, pageable);
        } else {
            result = repo.findAll(pageable);
        }

        return result.map(AdminPickupDTO::from);
    }

    public void schedulePickup(
            Long pickupId,
            LocalDate scheduledDate,
            String scheduledTime,
            Long pickupPersonId
    ) {
        PickupRequest req = repo.findById(pickupId)
                .orElseThrow(() -> new RuntimeException("Pickup not found"));

        User pickupPerson = userRepo.findById(pickupPersonId)
                .orElseThrow(() -> new RuntimeException("Pickup person not found"));

        req.setScheduledDate(scheduledDate);
        req.setScheduledTime(scheduledTime);
        req.setPickupPerson(pickupPerson);
        req.setStatus(PickupRequest.RequestStatus.ASSIGNED);

        repo.save(req);
    }


    public PickupRequest updateStatus(Long id, PickupRequest.RequestStatus newStatus) {

        PickupRequest req = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Pickup not found"));

        // Notify the user
        notificationService.createNotification(
                req.getUser().getId(),
                "Your pickup request #" + req.getId() + " is now " + newStatus,
                Notification.Type.INFO,
                "/requests"
        );

        // If completed: auto add to inventory
        if (newStatus == PickupRequest.RequestStatus.COMPLETED) {
            InventoryItem item = InventoryItem.builder()
                    .wasteType(req.getWasteType())
                    .weight(req.getWeight())
                    .quantity(1)
                    .notes("Auto-added from pickup ID " + req.getId())
                    .build();

            inventoryRepo.save(item);

            // Extra admin notification
            notificationService.createNotification(
                    1L, // assuming admin is ID 1
                    "Pickup #" + req.getId() + " completed and added to inventory",
                    Notification.Type.SUCCESS,
                    "/admin/inventory"
            );
        }

        req.setStatus(newStatus);
        return repo.save(req);
    }

    /** Latest 5 for dashboard */
    public List<PickupRequest> getLatestFive() {
        return repo.findTop5ByOrderByCreatedAtDesc();
    }

    public void assignPickupPerson(
            Long pickupId,
            Long pickupPersonId,
            LocalDate scheduledDate,
            String scheduledTime
    ) {
        PickupRequest pickup = pickupRepo.findById(pickupId)
                .orElseThrow(() -> new RuntimeException("Pickup not found"));

        if (pickup.getStatus() != PickupRequest.RequestStatus.PENDING &&
                pickup.getStatus() != PickupRequest.RequestStatus.APPROVED) {
            throw new RuntimeException("Pickup cannot be assigned");
        }

        User pickupPerson = userRepo.findById(pickupPersonId)
                .orElseThrow(() -> new RuntimeException("Pickup person not found"));

        if (!"PICKUP_PERSON".equals(pickupPerson.getRole())) {
            throw new RuntimeException("User is not a pickup person");
        }

        pickup.setPickupPerson(pickupPerson);
        pickup.setScheduledDate(scheduledDate);
        pickup.setScheduledTime(scheduledTime);
        pickup.setStatus(PickupRequest.RequestStatus.ASSIGNED);

        pickupRepo.save(pickup);
    }
}
