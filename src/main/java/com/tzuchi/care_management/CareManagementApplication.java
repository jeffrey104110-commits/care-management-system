package com.tzuchi.care_management;

import com.tzuchi.care_management.entity.User;
import com.tzuchi.care_management.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@SpringBootApplication
public class CareManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(CareManagementApplication.class, args);
	}

	// 新增這段：每次專案啟動時，會自動把 admin01 的密碼重新安全加密
	@Bean
	public CommandLineRunner initPasswords(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		return args -> {
			Optional<User> adminOptional = userRepository.findByUsername("admin01");
			if (adminOptional.isPresent()) {
				User admin = adminOptional.get();
				// 這裡會用你系統裡最正宗的 passwordEncoder 去把 admin123 加密
				String encodedPassword = passwordEncoder.encode("admin123");
				admin.setPassword(encodedPassword);
				userRepository.save(admin);
				System.out.println("====== [系統提示] admin01 的 BCrypt 加密密碼已自動重設完成！ ======");
			}
			// 找到你原本寫 userRepository.findByUsername("admin01") 的附近
			// 補上這段 family01 的自動初始化/密碼重置腳本：

			if (userRepository.findByUsername("family01").isEmpty()) {
				User family = new User();
				family.setUsername("family01");
				// 🎯 使用與林主任相同的 BCrypt 加密工具，將密碼設定為 family123
				family.setPassword(passwordEncoder.encode("family123"));
				family.setRealName("陳大德");
				family.setRole("FAMILY");
				family.setPhone("0912345678");
				userRepository.save(family);
				System.out.println("====== [系統提示] family01 測試家屬帳號已自動建立完成！ ======");
			} else {
				// 如果已經存在，也強制把密碼重刷成符合 BCrypt 的 family123，確保一定能登入
				User family = userRepository.findByUsername("family01").get();
				family.setPassword(passwordEncoder.encode("family123"));
				family.setRole("FAMILY"); // 確保角色正確
				userRepository.save(family);
				System.out.println("====== [系統提示] family01 的 BCrypt 加密密碼已確認同步完成！ ======");
			}
		};
	}
}