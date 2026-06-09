package com.tzuchi.care_management.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Data
@Entity
@Table(name = "elderly")
@SQLDelete(sql = "UPDATE elderly SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class Elderly {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, length = 10)
    private String gender;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    // 🎯 修正錯誤 1：對應 DTO 欄位，並對應資料庫的 id_card 欄位
    @Column(name = "id_card", length = 20)
    private String idCard;

    // 提供一個別名方法，完美解決 ElderlyService 呼叫 setIdCardNumber 的編譯錯誤
    public void setIdCardNumber(String idCardNumber) {
        this.idCard = idCardNumber;
    }

    // 🎯 修正錯誤 2：補上 Service 需要的病史紀錄欄位
    @Column(name = "medical_history", columnDefinition = "TEXT")
    private String medicalHistory;

    @Column(name = "room_number", length = 20)
    private String roomNumber;

    @Column(name = "bed_number", length = 20)
    private String bedNumber;

    @Column(name = "admission_date")
    private LocalDate admissionDate;

    // 🎯 修正錯誤 3：建立與家屬用戶的 ORM 一對一/多對一關聯
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "family_id") // 請確保資料庫欄位名稱正確
    private User familyUser;

    // 🎯 修正錯誤 4：建立與床位的 ORM 一對一關聯
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bed_id") // 請確保資料庫欄位名稱正確
    private Bed bed;

    @Column(nullable = false)
    private boolean deleted = false;
}