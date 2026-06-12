package com.buscost.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubsidyCalcResult {
    private Long routeId;
    private String routeName;
    private String townshipName;
    private String month;
    private BigDecimal totalCost;
    private Integer studentTrips;
    private BigDecimal operatingMileage;
    private BigDecimal subsidyRatePerStudent;
    private BigDecimal subsidyRatePerKm;
    private BigDecimal studentBasedSubsidy;
    private BigDecimal kmBasedSubsidy;
    private BigDecimal approvedSubsidy;
    private BigDecimal costPerStudent;
    private BigDecimal costPerKm;
}
