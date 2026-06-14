package com.buscost.entity;

import com.buscost.util.AmountCalcUtil;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "monthly_costs", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"route_id", "cost_month"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyCost {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @Column(nullable = false, length = 7)
    private String costMonth;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fuelCost;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal driverWage;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal escortWage;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal maintenanceCost;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal insuranceCost;

    @Transient
    public BigDecimal getTotalCost() {
        return AmountCalcUtil.calcTotalCost(fuelCost, driverWage, escortWage, maintenanceCost, insuranceCost);
    }
}
