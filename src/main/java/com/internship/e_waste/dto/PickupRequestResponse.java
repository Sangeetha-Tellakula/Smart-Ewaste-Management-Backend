package com.internship.e_waste.dto;

import com.internship.e_waste.model.PickupRequest;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Data
public class PickupRequestResponse {

    private Long id;
    private String wasteType;
    private double weight;
    private String fullAddress;
    private String pincode;
    private String status;
    private LocalDateTime createdAt;

    // 🔑 THIS is what frontend needs
    private Map<String, String> images = new HashMap<>();

    private static final String BASE_URL = "http://localhost:8080/uploads/";

    public static PickupRequestResponse from(PickupRequest p) {
        PickupRequestResponse r = new PickupRequestResponse();
        r.setId(p.getId());
        r.setWasteType(p.getWasteType());
        r.setWeight(p.getWeight());
        r.setFullAddress(p.getFullAddress());
        r.setPincode(p.getPincode());
        r.setStatus(p.getStatus().name());
        r.setCreatedAt(p.getCreatedAt());

        if (p.getFrontImage() != null)
            r.images.put("front", BASE_URL + p.getFrontImage());
        if (p.getBackImage() != null)
            r.images.put("back", BASE_URL + p.getBackImage());
        if (p.getLeftImage() != null)
            r.images.put("left", BASE_URL + p.getLeftImage());
        if (p.getRightImage() != null)
            r.images.put("right", BASE_URL + p.getRightImage());
        if (p.getTopImage() != null)
            r.images.put("top", BASE_URL + p.getTopImage());

        return r;
    }
}
