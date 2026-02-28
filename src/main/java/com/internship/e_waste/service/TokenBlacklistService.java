package com.internship.e_waste.service;

import com.internship.e_waste.model.BlacklistedToken;
import com.internship.e_waste.repository.BlacklistedTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private final BlacklistedTokenRepository repo;

    public void blacklistToken(String token, Instant expiresAt) {
        BlacklistedToken b = new BlacklistedToken();
        b.setToken(token);
        b.setExpiresAt(expiresAt);
        repo.save(b);
    }

    public boolean isBlacklisted(String token) {
        return repo.findByToken(token).isPresent();
    }
}
