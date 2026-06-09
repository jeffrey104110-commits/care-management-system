package com.tzuchi.care_management.repository;

import com.tzuchi.care_management.entity.Elderly;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ElderlyRepository extends JpaRepository<Elderly, Long> {

    // 1. 軟刪除：手動更新 deleted 標記
    @Modifying
    @Query("UPDATE Elderly e SET e.deleted = true WHERE e.id = :id")
    void softDeleteById(@Param("id") Long id);

    // 2. 查詢全部（自動排除已刪除的長者）
    @Query("SELECT e FROM Elderly e WHERE e.deleted = false")
    List<Elderly> findAllActive();
}