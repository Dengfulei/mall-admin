package com.example.malladmin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "buyers")
public class Buyer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String name;

    @Column(nullable = false, unique = true, length = 32)
    private String phone;

    @Column(nullable = false)
    private Integer totalOrderCount = 0;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalOrderAmount = BigDecimal.ZERO;

    private LocalDateTime lastOrderTime;
}
