package com.buscost.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubsidyRateVersionResponse {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Long id;
    private BigDecimal ratePerStudent;
    private BigDecimal ratePerKm;
    private String effectiveFrom;
    private String effectiveTo;
    private String description;
    private String createdAt;

    public static SubsidyRateVersionResponse from(com.buscost.entity.SubsidyRateVersion v) {
        return SubsidyRateVersionResponse.builder()
                .id(v.getId())
                .ratePerStudent(v.getRatePerStudent())
                .ratePerKm(v.getRatePerKm())
                .effectiveFrom(v.getEffectiveFrom())
                .effectiveTo(v.getEffectiveTo())
                .description(v.getDescription())
                .createdAt(v.getCreatedAt() != null ? v.getCreatedAt().format(FMT) : null)
                .build();
    }
}
