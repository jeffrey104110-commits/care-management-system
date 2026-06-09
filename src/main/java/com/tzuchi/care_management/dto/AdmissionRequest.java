package com.tzuchi.care_management.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class AdmissionRequest {
    private String name;
    private String gender;
    private LocalDate birthDate;
    private String idCardNumber;
    private String medicalHistory;

    private Long familyUserId; // 家屬的 User ID
    private Long bedId;        // 分配的床位 ID
}

