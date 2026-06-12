package com.buscost.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "settlements", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"route_id", "settlement_month"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Settlement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @Column(nullable = false, length = 7)
    private String settlementMonth;

    @Column(nullable = false, length = 100)
    private String transportCompany;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalCost;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subsidyRatePerStudent;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subsidyRatePerKm;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal studentBasedSubsidy;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal kmBasedSubsidy;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal approvedSubsidy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SettlementStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime confirmedAt;

    private LocalDateTime disbursedAt;

    public enum SettlementStatus {
        PENDING,
        CONFIRMED,
        DISBURSED
    }
}
