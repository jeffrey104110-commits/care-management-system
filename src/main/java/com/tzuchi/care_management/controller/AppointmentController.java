package com.tzuchi.care_management.controller;

import com.tzuchi.care_management.entity.Appointment;
import com.tzuchi.care_management.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    // 1. 取得所有預約 (GET /api/appointments)
    @GetMapping
    public List<Appointment> getAll() {
        return appointmentService.getAllAppointments();
    }

    // 2. 依據家屬查詢預約 (GET /api/appointments/family/{familyId})
    @GetMapping("/family/{familyId}")
    public List<Appointment> getByFamily(@PathVariable Long familyId) {
        return appointmentService.getAppointmentsByFamily(familyId);
    }

    // 3. 家屬新增預約 (POST /api/appointments)
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> payload) {
        try {
            Long familyId = Long.parseLong(payload.get("familyUserId").toString());
            Long elderlyId = Long.parseLong(payload.get("elderlyId").toString());
            String dateStr = payload.get("apptDate").toString(); // HTML5 Date 元件傳出的是 YYYY-MM-DD 橫線格式
            String timeSlot = payload.get("timeSlot").toString(); // MORNING / AFTERNOON / EVENING
            String purpose = payload.get("purpose") != null ? payload.get("purpose").toString() : "";

            Appointment appointment = appointmentService.createAppointment(familyId, elderlyId, dateStr, timeSlot, purpose);
            return ResponseEntity.ok(appointment);

        } catch (RuntimeException e) {
            // 🎯 防禦性商業設計：精準捕捉 Service 層丟出的業務防呆阻攔 (例如：找不到長者、預約衝突)
            // 將自訂錯誤文字直接包裝送回前端，並帶上 400 Bad Request 狀態碼
            return ResponseEntity.status(400).body(e.getMessage());
        } catch (Exception e) {
            // 捕捉其他未知的系統轉型異常
            return ResponseEntity.status(500).body("系統內部發生未預期錯誤：" + e.getMessage());
        }
    }

    // 4. 管理員審批預約 (PUT /api/appointments/{id}/status)
    @PutMapping("/{id}/status")
    public Appointment updateStatus(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        String status = payload.get("status"); // APPROVED 或 REJECTED
        return appointmentService.updateStatus(id, status);
    }
}