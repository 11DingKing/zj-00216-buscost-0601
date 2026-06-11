package com.buscost.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteComparison {
    private Long routeId;
    private String routeName;
    private String townshipName;
    private BigDecimal totalCost;
    private Integer totalStudentTrips;
    private BigDecimal totalOperatingMileage;
    private BigDecimal avgCostPerStudent;
    private BigDecimal avgCostPerKm;
    private Integer rankByStudentCost;
    private Integer rankByKmCost;
}
