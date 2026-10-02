package com.library.digitallibrarysystem.repository;

import com.library.digitallibrarysystem.entity.Resource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResourceRepository extends JpaRepository<Resource, Long> {
}