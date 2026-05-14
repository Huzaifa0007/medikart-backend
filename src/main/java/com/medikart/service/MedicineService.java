package com.medikart.service;

import com.medikart.dto.MedicineRequest;
import com.medikart.dto.MedicineResponse;

import java.util.List;

public interface MedicineService {

    MedicineResponse addMedicine(MedicineRequest request);

    List<MedicineResponse> getAllMedicines();

    MedicineResponse getMedicineById(Long id);

    List<MedicineResponse> searchMedicines(String keyword);

    List<MedicineResponse> getMedicinesByCategory(String category);

    MedicineResponse updateMedicine(Long id, MedicineRequest request);

    String deleteMedicine(Long id);
}