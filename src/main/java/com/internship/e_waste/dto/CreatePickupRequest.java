package com.internship.e_waste.dto;

import lombok.Data;
import jakarta.validation.constraints.*;

import lombok.Data;

@Data
public class CreatePickupRequest {

    @NotBlank(message = "Waste type is required")
    private String wasteType;

    @Min(value = 1, message = "Weight must be at least 1 kg")
    private double weight;

    @NotBlank(message = "Address is required")
    private String fullAddress;

    @Pattern(regexp = "^[0-9]{6}$", message = "Invalid pincode (must be 6 digits)")
    private String pincode;
}
