package com.tzuchi.care_management.service;

import com.tzuchi.care_management.entity.Appointment;
import com.tzuchi.care_management.entity.Elderly;
import com.tzuchi.care_management.entity.User;
import com.tzuchi.care_management.repository.AppointmentRepository;
import com.tzuchi.care_management.repository.ElderlyRepository;
import com.tzuchi.care_management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ElderlyRepository elderlyRepository;

    // 1. 取得所有預約 (管理員看)
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    // 2. 根據家屬使用者 ID 取得預約紀錄
    public List<Appointment> getAppointmentsByFamily(Long familyId) {
        // 注意：Repository 裡的方法名要與這裡對齊，稍後我們也會檢查 Repository
        return appointmentRepository.findByFamilyUserId(familyId);
    }

    // 3. 家屬提交新預約（升級防衝突版本）
    @Transactional
    public Appointment createAppointment(Long familyId, Long elderlyId, String dateStr, String timeSlot, String purpose) {
        User family = userRepository.findById(familyId)
                .orElseThrow(() -> new RuntimeException("找不到該家屬"));
        Elderly elderly = elderlyRepository.findById(elderlyId)
                .orElseThrow(() -> new RuntimeException("找不到該長者"));

        LocalDate targetDate = LocalDate.parse(dateStr);

        // 🎯 核心防禦鎖：調用 Repository 檢查時間是否衝突
        boolean isConflict = appointmentRepository.existsByElderlyIdAndApptDateAndTimeSlotAndStatusNot(
                elderlyId,
                targetDate,
                timeSlot,
                "REJECTED" // 排除掉已被拒絕的預約，因為被拒絕的時段應該釋放出來
        );

        if (isConflict) {
            // 丟出商業邏輯異常，這會觸發 @Transactional 自動回滾，且不允許寫入資料庫
            throw new RuntimeException("該時段此長者已有預約安排中（待審核或已核准），請選擇其他時段！");
        }

        Appointment appointment = new Appointment();
        appointment.setFamilyUser(family);
        appointment.setElderly(elderly);
        appointment.setApptDate(targetDate);
        appointment.setTimeSlot(timeSlot);
        appointment.setPurpose(purpose);
        appointment.setStatus("PENDING");

        return appointmentRepository.save(appointment);
    }

    // 在 AppointmentService 類別中加入以下方法
    public Appointment updateStatus(Long id, String status) {
        // 1. 先從資料庫撈出這筆預約
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("找不到該預約單"));

        // 2. 更新狀態
        appointment.setStatus(status);

        // 3. 存回資料庫
        return appointmentRepository.save(appointment);
    }


}