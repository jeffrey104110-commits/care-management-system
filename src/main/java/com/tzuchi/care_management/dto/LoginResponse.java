package com.tzuchi.care_management.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor // 自動生成全參數建構子
public class LoginResponse {
    private boolean success;
    private String message;
    private String username;
    private String realName;
    private String role;
}

