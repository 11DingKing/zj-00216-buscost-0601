package com.buscost.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteCostDetail {
    private Long routeId;
    private String routeName;
    private String townshipName;
    private String costMonth;
    private BigDecimal fuelCost;
    private BigDecimal driverWage;
    private BigDecimal escortWage;
    private BigDecimal maintenanceCost;
    private BigDecimal insuranceCost;
    private BigDecimal totalCost;
}
