package com.internship.e_waste.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Entity
@Table(name = "forgot_otps")
@Data
public class ForgotOtp {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;
    private String otp;
    private Instant expiresAt;
    private boolean verified = false;
}

