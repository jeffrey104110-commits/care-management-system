package com.tzuchi.care_management.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import java.time.ZonedDateTime;

@Data
@Entity
@Table(name = "caregivers")
public class Caregiver {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 10)
    private String gender;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(length = 100)
    private String specialty;

    @Column(nullable = false, length = 20)
    private String status = "AVAILABLE"; // AVAILABLE, ON_LEAVE, RESIGNED

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private ZonedDateTime createdAt;
}