package com.buscost.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyOperationResponse {
    private Long id;
    private Long routeId;
    private String routeName;
    private String townshipName;
    private String operationMonth;
    private Integer studentTrips;
    private BigDecimal operatingMileage;
}
