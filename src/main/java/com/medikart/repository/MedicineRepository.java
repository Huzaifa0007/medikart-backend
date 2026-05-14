package com.medikart.repository;

import com.medikart.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    List<Medicine> findByNameContainingIgnoreCase(String keyword);

    List<Medicine> findByCategoryIgnoreCase(String category);
}