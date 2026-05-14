package com.medikart.service.impl;

import com.medikart.dto.MedicineRequest;
import com.medikart.dto.MedicineResponse;
import com.medikart.entity.Medicine;
import com.medikart.repository.MedicineRepository;
import com.medikart.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicineServiceImpl implements MedicineService {

    private final MedicineRepository medicineRepository;

    @Override
    public MedicineResponse addMedicine(MedicineRequest request) {

        Medicine medicine = Medicine.builder()
                .name(request.getName())
                .brand(request.getBrand())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .category(request.getCategory())
                .imageUrl(request.getImageUrl())
                .prescriptionRequired(request.getPrescriptionRequired())
                .build();

        Medicine savedMedicine = medicineRepository.save(medicine);

        return mapToResponse(savedMedicine);
    }

    @Override
    public List<MedicineResponse> getAllMedicines() {

        return medicineRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public MedicineResponse getMedicineById(Long id) {

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicine not found"));

        return mapToResponse(medicine);
    }

    @Override
    public List<MedicineResponse> searchMedicines(String keyword) {

        return medicineRepository.findByNameContainingIgnoreCase(keyword)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<MedicineResponse> getMedicinesByCategory(String category) {

        return medicineRepository.findByCategoryIgnoreCase(category)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public MedicineResponse updateMedicine(Long id, MedicineRequest request) {

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicine not found"));

        medicine.setName(request.getName());
        medicine.setBrand(request.getBrand());
        medicine.setDescription(request.getDescription());
        medicine.setPrice(request.getPrice());
        medicine.setStock(request.getStock());
        medicine.setCategory(request.getCategory());
        medicine.setImageUrl(request.getImageUrl());
        medicine.setPrescriptionRequired(request.getPrescriptionRequired());

        Medicine updatedMedicine = medicineRepository.save(medicine);

        return mapToResponse(updatedMedicine);
    }

    @Override
    public String deleteMedicine(Long id) {

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicine not found"));

        medicineRepository.delete(medicine);

        return "Medicine deleted successfully";
    }

    private MedicineResponse mapToResponse(Medicine medicine) {

        return MedicineResponse.builder()
                .id(medicine.getId())
                .name(medicine.getName())
                .brand(medicine.getBrand())
                .description(medicine.getDescription())
                .price(medicine.getPrice())
                .stock(medicine.getStock())
                .category(medicine.getCategory())
                .imageUrl(medicine.getImageUrl())
                .prescriptionRequired(medicine.getPrescriptionRequired())
                .createdAt(medicine.getCreatedAt())
                .build();
    }
}