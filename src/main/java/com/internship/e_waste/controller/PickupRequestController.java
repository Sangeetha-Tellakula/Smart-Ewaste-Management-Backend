package com.internship.e_waste.controller;

import com.internship.e_waste.dto.PickupRequestResponse;
import com.internship.e_waste.dto.UpdatePickupRequest;
import com.internship.e_waste.model.PickupRequest;
import com.internship.e_waste.repository.PickupRequestRepository;
import com.internship.e_waste.service.PickupRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/pickup")
@RequiredArgsConstructor
public class PickupRequestController {

    private final PickupRequestService pickupService;
    private final PickupRequestRepository pickupRequestRepo;

    @PostMapping(
            value = "/create",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> createPickup(
            @RequestParam String wasteType,
            @RequestParam double weight,
            @RequestParam String fullAddress,
            @RequestParam String pincode,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String preferredDate,
            @RequestParam(required = false) String preferredTime,
            @RequestParam("images") List<MultipartFile> images,
            Authentication auth
    ) {
        Long userId = pickupService.getUserIdByEmail(auth.getName());
        return ResponseEntity.ok(
                pickupService.createWithImages(
                        userId, wasteType, weight, fullAddress, pincode,
                        description, preferredDate, preferredTime, images
                )
        );
    }


    @PostMapping(
            value = "/{id}/images",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> uploadImages(
            @PathVariable Long id,
            @RequestParam(required = false) MultipartFile front,
            @RequestParam(required = false) MultipartFile back,
            @RequestParam(required = false) MultipartFile left,
            @RequestParam(required = false) MultipartFile right,
            @RequestParam(required = false) MultipartFile top
    ) {
        PickupRequest req = pickupRequestRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (front != null && !front.isEmpty())
            req.setFrontImage(pickupService.save(front));

        if (back != null && !back.isEmpty())
            req.setBackImage(pickupService.save(back));

        if (left != null && !left.isEmpty())
            req.setLeftImage(pickupService.save(left));

        if (right != null && !right.isEmpty())
            req.setRightImage(pickupService.save(right));

        if (top != null && !top.isEmpty())
            req.setTopImage(pickupService.save(top));

        return ResponseEntity.ok(pickupRequestRepo.save(req));
    }



    @GetMapping("/my-requests")
    public ResponseEntity<?> myRequests(Authentication auth,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        Long userId = pickupService.getUserIdByEmail(auth.getName());
        Page<PickupRequest> p = pickupService.getUserRequests(userId, page, size);

        Page<PickupRequestResponse> response =
                p.map(PickupRequestResponse::from);

        return ResponseEntity.ok(response);

    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@Valid @PathVariable Long id, @RequestBody UpdatePickupRequest req, Authentication auth) {
        Long userId = pickupService.getUserIdByEmail(auth.getName());
        return ResponseEntity.ok(pickupService.updateRequest(userId, id, req));
    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity<?> cancel(@PathVariable Long id, Authentication auth) {
        Long userId = pickupService.getUserIdByEmail(auth.getName());
        return ResponseEntity.ok(pickupService.cancelRequest(userId, id));
    }
}
