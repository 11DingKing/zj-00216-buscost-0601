package com.buscost.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SettlementResponse {
    private Long id;
    private Long routeId;
    private String routeName;
    private String townshipName;
    private String settlementMonth;
    private String transportCompany;
    private BigDecimal totalCost;
    private BigDecimal subsidyPerStudent;
    private BigDecimal subsidyPerKm;
    private BigDecimal approvedSubsidy;
    private String status;
    private String createdAt;
    private String confirmedAt;
    private String disbursedAt;
}
