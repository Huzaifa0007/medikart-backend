package com.medikart.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class AdminDashboardResponse {

    private long totalMedicines;

    private long totalOrders;

    private BigDecimal totalRevenue;
}