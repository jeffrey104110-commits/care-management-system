package com.tzuchi.care_management.service;

import com.tzuchi.care_management.dto.AdmissionRequest;
import com.tzuchi.care_management.entity.Bed;
import com.tzuchi.care_management.entity.Elderly;
import com.tzuchi.care_management.entity.User;
import com.tzuchi.care_management.repository.BedRepository;
import com.tzuchi.care_management.repository.ElderlyRepository;
import com.tzuchi.care_management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ElderlyService {

    @Autowired
    private ElderlyRepository elderlyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BedRepository bedRepository;

    @Transactional // 確保資料一致性，如果中間出錯，所有資料庫變動都會收回（Rollback）
    public Elderly admitElderly(AdmissionRequest request) {
        // 1. 尋找對應的家屬
        User family = userRepository.findById(request.getFamilyUserId())
                .orElseThrow(() -> new RuntimeException("找不到指定的家屬帳號"));

        // 2. 尋找對應的床位，並檢查是否被佔用
        Bed bed = bedRepository.findById(request.getBedId())
                .orElseThrow(() -> new RuntimeException("找不到指定的床位"));

        if (bed.getIsOccupied()) {
            throw new RuntimeException("該床位已被佔用！");
        }

        // 3. 建立長者實體並填入資料
        Elderly elderly = new Elderly();
        elderly.setName(request.getName());
        elderly.setGender(request.getGender());
        elderly.setBirthDate(request.getBirthDate());
        elderly.setIdCardNumber(request.getIdCardNumber());
        elderly.setMedicalHistory(request.getMedicalHistory());

        // 綁定一對一與多對一關聯
        elderly.setFamilyUser(family);
        elderly.setBed(bed);

        // 4. 將床位狀態更新為「已佔用」
        bed.setIsOccupied(true);
        bedRepository.save(bed);

        // 5. 儲存長者檔案並回傳
        return elderlyRepository.save(elderly);
    }
    @Transactional
    public void dischargeElderly(Long elderlyId) {
        // 1. 找到長者
        Elderly elderly = elderlyRepository.findById(elderlyId)
                .orElseThrow(() -> new RuntimeException("找不到該長者"));

        // 2. 釋放床位（這是商務邏輯，必須在刪除長者前執行）
        Bed bed = elderly.getBed();
        if (bed != null) {
            bed.setIsOccupied(false);
            bedRepository.save(bed);
        }

        // 3. 刪除長者（因為你加了 @SQLDelete，這會觸發 update...set deleted = true）
        elderlyRepository.delete(elderly);
    }
}

