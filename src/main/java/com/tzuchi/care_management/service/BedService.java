package com.tzuchi.care_management.service;

import com.tzuchi.care_management.entity.Bed;
import com.tzuchi.care_management.repository.BedRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BedService {

    @Autowired
    private BedRepository bedRepository;

    // 獲取系統內所有的床位清單
    public List<Bed> getAllBeds() {
        return bedRepository.findAll();
    }

    // 僅獲取目前沒有人入住的空床清單
    public List<Bed> getEmptyBeds() {
        return bedRepository.findByIsOccupied(false);
    }
}