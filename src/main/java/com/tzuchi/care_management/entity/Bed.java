package com.tzuchi.care_management.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "beds", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"room_number", "bed_number"})
})
public class Bed {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_number", nullable = false, length = 10)
    private String roomNumber;

    @Column(name = "bed_number", nullable = false, length = 10)
    private String bedNumber;

    @Column(name = "is_occupied", nullable = false)
    private Boolean isOccupied = false;

    @Column(length = 255)
    private String note;
}