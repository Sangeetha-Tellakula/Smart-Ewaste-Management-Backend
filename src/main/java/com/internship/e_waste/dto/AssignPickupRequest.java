package com.internship.e_waste.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class AssignPickupRequest {
    private LocalDate scheduledDate;
    private String scheduledTime;
}

