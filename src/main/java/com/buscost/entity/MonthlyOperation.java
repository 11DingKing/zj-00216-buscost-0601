package com.buscost.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "monthly_operations", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"route_id", "operation_month"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyOperation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @Column(nullable = false, length = 7)
    private String operationMonth;

    @Column(nullable = false)
    private Integer studentTrips;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal operatingMileage;
}
