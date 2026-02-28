package com.internship.e_waste.service;

import com.internship.e_waste.model.ForgotOtp;
import com.internship.e_waste.repository.ForgotOtpRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final ForgotOtpRepository repo;

    public String generateAndSaveOtp(String email) {
        String otp = String.format("%06d", new Random().nextInt(1_000_000));
        ForgotOtp f = repo.findByEmail(email).orElse(new ForgotOtp());
        f.setEmail(email);
        f.setOtp(otp);
        f.setExpiresAt(Instant.now().plusSeconds(5 * 60)); // 5 minutes
        f.setVerified(false);
        repo.save(f);

        // In prod: send email. For now, log
        System.out.println("OTP for " + email + " = " + otp);
        return otp;
    }

    public void verifyOtp(String email, String otp) {
        ForgotOtp f = repo.findByEmailAndOtp(email, otp)
                .orElseThrow(() -> new IllegalArgumentException("Invalid OTP"));

        if (f.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("OTP expired");
        }
        f.setVerified(true);
        repo.save(f);
    }

    public boolean isVerified(String email) {
        return repo.findByEmail(email).map(ForgotOtp::isVerified).orElse(false);
    }

    public void clearOtp(String email) {
        repo.findByEmail(email).ifPresent(repo::delete);
    }
}
