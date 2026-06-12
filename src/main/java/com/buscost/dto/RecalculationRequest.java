package com.buscost.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecalculationRequest {
    private List<String> months;
    private List<Long> routeIds;
    private Long newRateVersionId;
}
