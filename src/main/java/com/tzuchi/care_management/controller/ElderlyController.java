package com.tzuchi.care_management.controller;

import com.tzuchi.care_management.dto.AdmissionRequest;
import com.tzuchi.care_management.entity.Elderly;
import com.tzuchi.care_management.service.ElderlyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/elderly")
@CrossOrigin(origins = "*")
public class ElderlyController {

    @Autowired
    private ElderlyService elderlyService;

    // 網址: POST http://localhost:8080/api/elderly/admission
    @PostMapping("/admission")
    public ResponseEntity<?> admitElderly(@RequestBody AdmissionRequest request) {
        try {
            Elderly savedElderly = elderlyService.admitElderly(request);
            return ResponseEntity.ok(savedElderly);
        } catch (RuntimeException e) {
            // 如果床位被佔用或找不到家屬，回傳 HTTP 400 錯誤訊息
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

