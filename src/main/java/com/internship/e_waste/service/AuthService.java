package com.internship.e_waste.service;

import com.internship.e_waste.dto.*;
import com.internship.e_waste.exception.EmailAlreadyExistsException;
import com.internship.e_waste.model.Notification;
import com.internship.e_waste.model.User;
import com.internship.e_waste.repository.UserRepository;
import com.internship.e_waste.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;
    private final OtpService otpService;
    private final TokenBlacklistService blacklistService;
    private final NotificationService notificationService;

    @Autowired
    private JwtService jwtService;

    public User register(RegisterRequest request) {

        // DTO validation already ran, but we enforce here too
        String email = request.getEmail().trim().toLowerCase();

        // FIRST — check format (so service never queries DB on invalid email)
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }

        // SECOND — check duplicate only if format valid
        if (userRepository.findByEmail(email).isPresent()) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        // now safely create user
        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPassword(encoder.encode(request.getPassword()));
        user.setRole("USER");

        return userRepository.save(user);
    }



    // 🔹 UPDATE PASSWORD WITH VALIDATION
    public void updatePassword(String email, UpdatePasswordRequest req) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!encoder.matches(req.getOldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }

        if (req.getNewPassword().length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters");
        }

        if (encoder.matches(req.getNewPassword(), user.getPassword())) {
            throw new IllegalArgumentException("New password must be different from old password");
        }

        user.setPassword(encoder.encode(req.getNewPassword()));
        userRepository.save(user);
    }

    // 🔹 DELETE USER VALIDATION
    public String deleteUser(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid user id");
        }

        User user = getUserById(id);

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new IllegalArgumentException("Admin account cannot be deleted");
        }

        userRepository.deleteById(id);
        return "User deleted successfully";
    }

    // 🔹 FORGOT PASSWORD VALIDATION
    public String forgotPassword(String email) {

        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }

        userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("No user registered with this email"));

        return otpService.generateAndSaveOtp(email);
    }

    // 🔹 VERIFY OTP
    public void verifyOtp(String email, String otp) {

        if (otp == null || otp.trim().length() != 6) {
            throw new IllegalArgumentException("Invalid OTP format");
        }

        otpService.verifyOtp(email, otp);
    }

    // 🔹 RESET PASSWORD VALIDATION
    public void resetPassword(ResetPasswordRequest req) {

        if (!otpService.isVerified(req.getEmail())) {
            throw new IllegalArgumentException("OTP not verified for this email");
        }

        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (req.getNewPassword().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }

        user.setPassword(encoder.encode(req.getNewPassword()));
        userRepository.save(user);

        otpService.clearOtp(req.getEmail());
    }

    // 🔹 LOGOUT + TOKEN BLACKLIST LOGIC
    public void logout(String token, Instant expiresAt) {
        if (token == null || token.isEmpty()) {
            throw new IllegalArgumentException("Token missing");
        }
        blacklistService.blacklistToken(token, expiresAt);
    }

    // 🔹 GET USER BY ID WITH VALIDATION
    public User getUserById(Long id) {
        if (id == null || id <= 0)
            throw new IllegalArgumentException("Invalid id");

        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    // 🔹 GET ALL USERS (for admin panel)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // 🔹 UPDATE USER INFO
    public User updateUser(Long id, UpdateUserRequest req) {
        User user = getUserById(id);

        if (req.getEmail() != null) {
            if (!req.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new IllegalArgumentException("Invalid email format");
            }
            user.setEmail(req.getEmail());
        }

        if (req.getName() != null && !req.getName().trim().isEmpty()) {
            user.setName(req.getName());
        }

        return userRepository.save(user);
    }

    // 🔹 PROMOTE USER WITH VALIDATION
    public void promoteUser(Long id) {

        User user = getUserById(id);

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new IllegalArgumentException("User is already an admin");
        }

        user.setRole("ADMIN");
        userRepository.save(user);

        notificationService.createNotification(
                user.getId(),
                "Congratulations! You are promoted to ADMIN",
                Notification.Type.SUCCESS,
                "/admin/dashboard"
        );
    }

    // 🔹 GET USER BY EMAIL
    public User getUserByEmail(String email) {

        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found with given email"));
    }

    // 🔹 EXTRACT USER ID FROM TOKEN
    public Long getUserIdFromToken(String tokenHeader) {

        if (tokenHeader == null || !tokenHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Invalid token format");
        }

        String token = tokenHeader.substring(7);
        String email = jwtService.extractUsername(token);

        return userRepository.findByEmail(email)
                .map(User::getId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public void promoteToPickupPerson(Long id) {
        User user = getUserById(id);
        user.setRole("PICKUP_PERSON");
        userRepository.save(user);
    }

}
