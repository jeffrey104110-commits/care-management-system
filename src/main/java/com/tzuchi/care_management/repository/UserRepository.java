package com.tzuchi.care_management.repository;

import com.tzuchi.care_management.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Spring Data JPA 非常神奇，它會根據方法名稱自動生成 SQL 語句
    // 這句代表：SELECT * FROM users WHERE username = ?
    Optional<User> findByUsername(String username);
}

