package com.tzuchi.care_management.service;

import com.tzuchi.care_management.dto.LoginRequest;
import com.tzuchi.care_management.dto.LoginResponse;
import com.tzuchi.care_management.entity.User;
import com.tzuchi.care_management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder; // 新增這行
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder; // 注入我們剛剛做好的加密大腦

    public LoginResponse login(LoginRequest request) {
        Optional<User> userOptional = userRepository.findByUsername(request.getUsername());

        if (userOptional.isEmpty()) {
            return new LoginResponse(false, "帳號不存在", null, null, null);
        }

        User user = userOptional.get();

        // ❌ 舊程式碼：if (!user.getPassword().equals(request.getPassword()))
        //  BCrypt 密碼比對：傳入 (前端傳來的明文, 資料庫存的密文)
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return new LoginResponse(false, "密碼錯誤", null, null, null);
        }

        return new LoginResponse(true, "登入成功", user.getUsername(), user.getRealName(), user.getRole());
    }
}