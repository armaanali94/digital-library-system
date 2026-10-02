package com.library.digitallibrarysystem.repository;

import com.library.digitallibrarysystem.entity.Borrow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowRepository extends JpaRepository<Borrow, Long> {

    List<Borrow> findByUser_Id(Long userId);
}