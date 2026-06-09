package com.tzuchi.care_management.repository;

import com.tzuchi.care_management.entity.Caregiver;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CaregiverRepository extends JpaRepository<Caregiver, Long> {
    // 這裡繼承 JpaRepository 就能獲得基礎的增刪改查功能了！
}

