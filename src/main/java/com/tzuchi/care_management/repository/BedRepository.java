package com.tzuchi.care_management.repository;

import com.tzuchi.care_management.entity.Bed;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BedRepository extends JpaRepository<Bed, Long> {
    // 自動生成 SQL: SELECT * FROM beds WHERE is_occupied = ?
    // 用來給前端篩選「只看空床」或「只看已入住床位」
    List<Bed> findByIsOccupied(Boolean isOccupied);
}