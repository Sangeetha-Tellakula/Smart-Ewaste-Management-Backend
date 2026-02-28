package com.internship.e_waste.service;

import com.internship.e_waste.dto.CreatePickupRequest;
import com.internship.e_waste.dto.UpdatePickupRequest;
import com.internship.e_waste.model.Notification;
import com.internship.e_waste.model.PickupRequest;
import com.internship.e_waste.model.User;
import com.internship.e_waste.repository.PickupRequestRepository;
import com.internship.e_waste.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PickupRequestService {

    private final PickupRequestRepository pickupRepo;
    private final UserRepository userRepo;
    private final NotificationService notificationService;

    // ✅ Better upload directory (inside Spring Boot project)
    private static final String UPLOAD_DIR = "uploads/";

    // ==============================
    // CREATE WITH IMAGES
    // ==============================
    public PickupRequest createWithImages(
            Long userId,
            String wasteType,
            double weight,
            String fullAddress,
            String pincode,
            String description,
            String preferredDate,
            String preferredTime,
            List<MultipartFile> images
    ) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        PickupRequest req = PickupRequest.builder()
                .wasteType(wasteType)
                .weight(weight)
                .fullAddress(fullAddress)
                .pincode(pincode)
                .description(description)
                .preferredDate(preferredDate != null ? LocalDate.parse(preferredDate) : null)
                .preferredTime(preferredTime)
                .user(user)
                .status(PickupRequest.RequestStatus.PENDING)
                .build();

        // ✅ Flexible image saving (1 to 5 images allowed)
        if (images != null && !images.isEmpty()) {

            if (images.size() > 0 && !images.get(0).isEmpty())
                req.setFrontImage(save(images.get(0)));

            if (images.size() > 1 && !images.get(1).isEmpty())
                req.setBackImage(save(images.get(1)));

            if (images.size() > 2 && !images.get(2).isEmpty())
                req.setLeftImage(save(images.get(2)));

            if (images.size() > 3 && !images.get(3).isEmpty())
                req.setRightImage(save(images.get(3)));

            if (images.size() > 4 && !images.get(4).isEmpty())
                req.setTopImage(save(images.get(4)));
        }

        return pickupRepo.save(req);
    }

    // ==============================
    // SAVE IMAGE METHOD
    // ==============================
    public String save(MultipartFile file) {
        try {
            // ✅ Create directory if it doesn't exist
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return fileName;

        } catch (IOException e) {
            e.printStackTrace(); // 🔥 Show real error in console
            throw new RuntimeException("Image upload failed: " + e.getMessage(), e);
        }
    }

    // ==============================
    // DELETE OLD IMAGE (optional use)
    // ==============================
    private void deleteOld(String fileName) {
        try {
            Files.deleteIfExists(Paths.get(UPLOAD_DIR).resolve(fileName));
        } catch (IOException ignored) {}
    }

    // ==============================
    // OTHER METHODS (unchanged)
    // ==============================

    public Page<PickupRequest> getUserRequests(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return pickupRepo.findByUserId(userId, pageable);
    }

    public PickupRequest updateRequest(Long userId, Long requestId, UpdatePickupRequest data) {

        PickupRequest req = pickupRepo.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        if (!req.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Unauthorized");
        }

        if (req.getStatus() != PickupRequest.RequestStatus.PENDING) {
            throw new IllegalArgumentException("Cannot update request in current status");
        }

        if (data.getWasteType() != null) req.setWasteType(data.getWasteType());
        if (data.getWeight() > 0) req.setWeight(data.getWeight());
        if (data.getFullAddress() != null) req.setFullAddress(data.getFullAddress());
        if (data.getPincode() != null) req.setPincode(data.getPincode());

        return pickupRepo.save(req);
    }

    public PickupRequest cancelRequest(Long userId, Long requestId) {

        PickupRequest req = pickupRepo.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        if (!req.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Unauthorized");
        }

        if (req.getStatus() != PickupRequest.RequestStatus.PENDING) {
            throw new IllegalArgumentException("Cannot cancel after approved/rejected/completed");
        }

        req.setStatus(PickupRequest.RequestStatus.CANCELLED);
        PickupRequest saved = pickupRepo.save(req);

        // 🔔 Notify admins
        userRepo.findAll().stream()
                .filter(u -> "ADMIN".equalsIgnoreCase(u.getRole()))
                .forEach(admin ->
                        notificationService.createNotification(
                                admin.getId(),
                                "Pickup request #" + saved.getId() +
                                        " was cancelled by " + req.getUser().getEmail(),
                                Notification.Type.WARNING,
                                "/admin/pickups"
                        )
                );

        return saved;
    }

    public Long getUserIdByEmail(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"))
                .getId();
    }
}