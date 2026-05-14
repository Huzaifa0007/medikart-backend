package com.medikart.controller;

import com.medikart.dto.MedicineRequest;
import com.medikart.dto.MedicineResponse;
import com.medikart.service.MedicineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
public class MedicineController {

    private final MedicineService medicineService;

    @PostMapping
    public MedicineResponse addMedicine(
            @Valid @RequestBody MedicineRequest request
    ) {

        return medicineService.addMedicine(request);
    }

    @GetMapping
    public List<MedicineResponse> getAllMedicines() {

        return medicineService.getAllMedicines();
    }

    @GetMapping("/{id}")
    public MedicineResponse getMedicineById(
            @PathVariable Long id
    ) {

        return medicineService.getMedicineById(id);
    }

    @GetMapping("/search")
    public List<MedicineResponse> searchMedicines(
            @RequestParam String keyword
    ) {

        return medicineService.searchMedicines(keyword);
    }

    @GetMapping("/category")
    public List<MedicineResponse> getMedicinesByCategory(
            @RequestParam String category
    ) {

        return medicineService.getMedicinesByCategory(category);
    }

    @PutMapping("/{id}")
    public MedicineResponse updateMedicine(
            @PathVariable Long id,
            @Valid @RequestBody MedicineRequest request
    ) {

        return medicineService.updateMedicine(id, request);
    }

    @DeleteMapping("/{id}")
    public String deleteMedicine(
            @PathVariable Long id
    ) {

        return medicineService.deleteMedicine(id);
    }
}