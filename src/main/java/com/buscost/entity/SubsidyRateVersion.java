package com.buscost.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "subsidy_rate_versions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubsidyRateVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal ratePerStudent;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal ratePerKm;

    @Column(nullable = false, length = 7)
    private String effectiveFrom;

    @Column(length = 7)
    private String effectiveTo;

    @Column(length = 200)
    private String description;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}
