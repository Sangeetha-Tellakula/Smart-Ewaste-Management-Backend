package com.internship.e_waste.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PickupRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String wasteType;
    private double weight;

    @Column(length = 1000)
    private String fullAddress;

    private String pincode;

    private String description;

    // USER preference
    private LocalDate preferredDate;
    private String preferredTime;

    // ADMIN scheduling
    private LocalDate scheduledDate;
    private String scheduledTime;

    // images
    private String frontImage;
    private String backImage;
    private String leftImage;
    private String rightImage;
    private String topImage;

    @ManyToOne
    private User user;

    @ManyToOne
    @JoinColumn(name = "pickup_person_id")
    private User pickupPerson;

    @Enumerated(EnumType.STRING)
    private RequestStatus status = RequestStatus.PENDING;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }


    public enum RequestStatus {
        PENDING,
        ASSIGNED,
        COMPLETED,
        CANCELLED,
        REJECTED,
        APPROVED,
        IN_PROGRESS

    }
}
