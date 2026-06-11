package com.buscost.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "townships")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Township {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;
}
