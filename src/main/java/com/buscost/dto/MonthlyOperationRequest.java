package com.buscost.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyOperationRequest {
    private Long routeId;
    private String operationMonth;
    private Integer studentTrips;
    private BigDecimal operatingMileage;
}
