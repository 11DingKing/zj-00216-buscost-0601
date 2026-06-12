package com.buscost.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecalculationResponse {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Long id;
    private String batchId;
    private Long routeId;
    private String routeName;
    private String townshipName;
    private String month;
    private Long oldRateVersionId;
    private Long newRateVersionId;
    private BigDecimal oldRatePerStudent;
    private BigDecimal oldRatePerKm;
    private BigDecimal newRatePerStudent;
    private BigDecimal newRatePerKm;
    private BigDecimal oldStudentBasedSubsidy;
    private BigDecimal oldKmBasedSubsidy;
    private BigDecimal oldApprovedSubsidy;
    private BigDecimal newStudentBasedSubsidy;
    private BigDecimal newKmBasedSubsidy;
    private BigDecimal newApprovedSubsidy;
    private BigDecimal subsidyDifference;
    private String recalculatedAt;

    public static RecalculationResponse from(com.buscost.entity.SubsidyRecalculation r) {
        return RecalculationResponse.builder()
                .id(r.getId())
                .batchId(r.getBatchId())
                .routeId(r.getRoute().getId())
                .routeName(r.getRoute().getName())
                .townshipName(r.getRoute().getTownship().getName())
                .month(r.getMonth())
                .oldRateVersionId(r.getOldRateVersion() != null ? r.getOldRateVersion().getId() : null)
                .newRateVersionId(r.getNewRateVersion() != null ? r.getNewRateVersion().getId() : null)
                .oldRatePerStudent(r.getOldRatePerStudent())
                .oldRatePerKm(r.getOldRatePerKm())
                .newRatePerStudent(r.getNewRatePerStudent())
                .newRatePerKm(r.getNewRatePerKm())
                .oldStudentBasedSubsidy(r.getOldStudentBasedSubsidy())
                .oldKmBasedSubsidy(r.getOldKmBasedSubsidy())
                .oldApprovedSubsidy(r.getOldApprovedSubsidy())
                .newStudentBasedSubsidy(r.getNewStudentBasedSubsidy())
                .newKmBasedSubsidy(r.getNewKmBasedSubsidy())
                .newApprovedSubsidy(r.getNewApprovedSubsidy())
                .subsidyDifference(r.getSubsidyDifference())
                .recalculatedAt(r.getRecalculatedAt() != null ? r.getRecalculatedAt().format(FMT) : null)
                .build();
    }
}
