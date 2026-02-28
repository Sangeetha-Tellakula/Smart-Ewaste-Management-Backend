package com.internship.e_waste.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class VerifyOtpRequest {

    @Email(message = "Invalid email address")
    @NotBlank(message = "Email is required")
    private String email;

    @Size(min = 6, max = 6, message = "OTP must be 6 digits")
    @NotBlank(message = "OTP cannot be empty")
    private String otp;
}
