package com.buscost.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "routes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Route {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "township_id", nullable = false)
    private Township township;

    @Column(nullable = false, length = 100)
    private String transportCompany;

    @Column(nullable = false)
    private Integer operatingDaysPerMonth;
}
