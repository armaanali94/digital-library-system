package com.library.digitallibrarysystem.repository;

import com.library.digitallibrarysystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);
}