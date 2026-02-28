package com.internship.e_waste.dto;

import com.internship.e_waste.model.PickupRequest;
import lombok.Data;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Data
public class AdminPickupDTO {

    private Long id;
    private String wasteType;
    private double weight;
    private String status;
    private String fullAddress;

    private LocalDate preferredDate;
    private String preferredTime;

    private LocalDate scheduledDate;
    private String scheduledTime;

    private String userEmail;
    private String pickupPersonName;

    private Map<String, String> images = new HashMap<>();

    private static final String BASE_URL = "http://localhost:8080/uploads/";

    public static AdminPickupDTO from(PickupRequest p) {
        AdminPickupDTO d = new AdminPickupDTO();

        d.id = p.getId();
        d.wasteType = p.getWasteType();
        d.weight = p.getWeight();
        d.status = p.getStatus().name();
        d.fullAddress = p.getFullAddress();

        d.preferredDate = p.getPreferredDate();
        d.preferredTime = p.getPreferredTime();
        d.scheduledDate = p.getScheduledDate();
        d.scheduledTime = p.getScheduledTime();

        d.userEmail = p.getUser().getEmail();

        if (p.getPickupPerson() != null) {
            d.pickupPersonName = p.getPickupPerson().getName();
        }

        if (p.getFrontImage() != null) d.images.put("front", BASE_URL + p.getFrontImage());
        if (p.getBackImage() != null) d.images.put("back", BASE_URL + p.getBackImage());
        if (p.getLeftImage() != null) d.images.put("left", BASE_URL + p.getLeftImage());
        if (p.getRightImage() != null) d.images.put("right", BASE_URL + p.getRightImage());
        if (p.getTopImage() != null) d.images.put("top", BASE_URL + p.getTopImage());

        return d;
    }
}
