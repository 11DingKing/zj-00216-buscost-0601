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
    private BigDecimal subsidyPerStudent;
    private BigDecimal subsidyPerKm;
}
