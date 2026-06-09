package com.tzuchi.care_management.controller;

import com.tzuchi.care_management.entity.Bed;
import com.tzuchi.care_management.service.BedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/beds")
@CrossOrigin(origins = "*") // 允許跨域串接
public class BedController {

    @Autowired
    private BedService bedService;

    // 網址: GET http://localhost:8080/api/beds
    // 作用: 獲取所有床位
    @GetMapping
    public ResponseEntity<List<Bed>> getAllBeds() {
        return ResponseEntity.ok(bedService.getAllBeds());
    }

    // 網址: GET http://localhost:8080/api/beds/empty
    // 作用: 只獲取空床
    @GetMapping("/empty")
    public ResponseEntity<List<Bed>> getEmptyBeds() {
        return ResponseEntity.ok(bedService.getEmptyBeds());
    }
}