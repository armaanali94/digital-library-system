package com.library.digitallibrarysystem.repository;

import com.library.digitallibrarysystem.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author, Long> {
}