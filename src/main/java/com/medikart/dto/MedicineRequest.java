package com.medikart.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MedicineRequest {

    @NotBlank
    private String name;

    private String brand;

    private String description;

    @NotNull
    @DecimalMin("1.0")
    private BigDecimal price;

    @NotNull
    @Min(0)
    private Integer stock;

    private String category;

    private String imageUrl;

    private Boolean prescriptionRequired = false;;
}