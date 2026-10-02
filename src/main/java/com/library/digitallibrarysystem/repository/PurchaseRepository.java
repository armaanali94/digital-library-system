package com.library.digitallibrarysystem.repository;

import com.library.digitallibrarysystem.entity.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    List<Purchase> findByUser_Id(Long userId);
}
