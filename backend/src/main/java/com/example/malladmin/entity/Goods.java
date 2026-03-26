package com.example.malladmin.entity;

import com.example.malladmin.enums.GoodsStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "goods")
public class Goods extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(nullable = false, length = 255)
    private String mainImage;

    @Lob
    private String galleryImages;

    @Lob
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal salePrice;

    @Column(precision = 10, scale = 2)
    private BigDecimal marketPrice;

    @Column(nullable = false)
    private Integer stock;

    @Column(nullable = false)
    private Integer warningStock = 0;

    @Column(nullable = false)
    private Long categoryId;

    @Lob
    private String attributes;

    private String tags;

    private LocalDateTime publishTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private GoodsStatus status;

    private String rejectReason;

    @Column(nullable = false)
    private Boolean deleted = false;
}
