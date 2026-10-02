package com.library.digitallibrarysystem.repository;

import com.library.digitallibrarysystem.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}