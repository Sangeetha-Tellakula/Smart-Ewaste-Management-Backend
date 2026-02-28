package com.internship.e_waste.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UpdatePickupRequest {

    @NotBlank(message = "Waste type cannot be empty")
    private String wasteType;

    @Min(value = 1, message = "Weight must be minimum 1 kg")
    private double weight;

    @NotBlank(message = "Address is required")
    private String fullAddress;

    @Pattern(regexp = "^[0-9]{6}$", message = "Invalid pincode")
    private String pincode;
}
