package com.tzuchi.care_management.controller;

import com.tzuchi.care_management.dto.LoginRequest;
import com.tzuchi.care_management.dto.LoginResponse;
import com.tzuchi.care_management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response = userService.login(loginRequest);
            if (response.isSuccess()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(401).body(response);
            }
        } catch (Exception e) {
            // ❌ 如果後端程式碼炸開了，這行會把真正的原因印在 IntelliJ 底部！
            e.printStackTrace();
            return ResponseEntity.status(500).body("後端發生崩潰，原因: " + e.getMessage());
        }
    }
}