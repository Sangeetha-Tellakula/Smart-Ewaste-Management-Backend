package com.internship.e_waste.repository;

import com.internship.e_waste.model.ForgotOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ForgotOtpRepository extends JpaRepository<ForgotOtp, Long> {
    Optional<ForgotOtp> findByEmail(String email);
    Optional<ForgotOtp> findByEmailAndOtp(String email, String otp);
}
