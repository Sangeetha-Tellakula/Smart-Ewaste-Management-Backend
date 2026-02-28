package com.internship.e_waste.controller;

import com.internship.e_waste.model.User;
import com.internship.e_waste.repository.UserRepository;
import com.internship.e_waste.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AuthService authService;
    private final UserRepository userRepository;

    // Promote user → ADMIN
    @PatchMapping("/promote/{id}")
    public ResponseEntity<String> promoteToAdmin(@PathVariable Long id) {
        authService.promoteUser(id);
        return ResponseEntity.ok("User promoted to admin");
    }

    // Promote user → PICKUP_PERSON
    @PatchMapping("/promote/pickup-person/{id}")
    public ResponseEntity<String> promoteToPickupPerson(@PathVariable Long id) {
        authService.promoteToPickupPerson(id);
        return ResponseEntity.ok("User promoted to pickup person");
    }


    // Get all users
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(authService.getAllUsers());
    }

    @GetMapping("/pickup-persons")
    public List<User> getPickupPersons() {
        return userRepository.findByRole("PICKUP_PERSON");
    }

}
