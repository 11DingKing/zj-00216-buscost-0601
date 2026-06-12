package com.buscost.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubsidyRateVersionRequest {
    private BigDecimal ratePerStudent;
    private BigDecimal ratePerKm;
    private String effectiveFrom;
    private String effectiveTo;
    private String description;
}
