package com.buscost.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "subsidy_recalculations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubsidyRecalculation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 36)
    private String batchId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @Column(nullable = false, length = 7)
    private String month;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "old_rate_version_id")
    private SubsidyRateVersion oldRateVersion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "new_rate_version_id")
    private SubsidyRateVersion newRateVersion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal oldRatePerStudent;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal oldRatePerKm;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal newRatePerStudent;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal newRatePerKm;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal oldStudentBasedSubsidy;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal oldKmBasedSubsidy;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal oldApprovedSubsidy;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal newStudentBasedSubsidy;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal newKmBasedSubsidy;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal newApprovedSubsidy;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subsidyDifference;

    @Column(nullable = false)
    private LocalDateTime recalculatedAt;
}
