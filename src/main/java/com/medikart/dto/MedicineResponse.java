package com.medikart.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class MedicineResponse {

    private Long id;

    private String name;

    private String brand;

    private String description;

    private BigDecimal price;

    private Integer stock;

    private String category;

    private String imageUrl;

    private Boolean prescriptionRequired;

    private LocalDateTime createdAt;
}