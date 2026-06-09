package com.tzuchi.care_management.repository;

import com.tzuchi.care_management.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByFamilyUserId(Long familyUserId);

    // 🎯 新增：檢查該長者在該日期、該時段，是否已有「非拒絕」的預約紀錄
    // StatusNot 的意思是：只要狀態不是 REJECTED (也就是 PENDING 或 APPROVED 都算)
    boolean existsByElderlyIdAndApptDateAndTimeSlotAndStatusNot(
            Long elderlyId,
            LocalDate apptDate,
            String timeSlot,
            String status
    );
}

