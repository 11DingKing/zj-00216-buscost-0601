package com.buscost.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TownshipSubsidySummary {
    private Long townshipId;
    private String townshipName;
    private Integer routeCount;
    private BigDecimal totalSubsidy;
    private Integer totalStudentTrips;
    private BigDecimal avgSubsidyPerStudent;
}
