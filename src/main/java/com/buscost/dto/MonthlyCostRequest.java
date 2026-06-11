package com.buscost.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyCostRequest {
    private Long routeId;
    private String costMonth;
    private BigDecimal fuelCost;
    private BigDecimal driverWage;
    private BigDecimal escortWage;
    private BigDecimal maintenanceCost;
    private BigDecimal insuranceCost;
}
