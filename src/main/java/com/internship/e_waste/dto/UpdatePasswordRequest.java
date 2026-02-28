package com.internship.e_waste.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdatePasswordRequest {

    @NotBlank(message = "Old password cannot be empty")
    private String oldPassword;

    @Size(min = 6, message = "New password must be at least 6 characters long")
    @NotBlank(message = "New password cannot be empty")
    private String newPassword;
}
