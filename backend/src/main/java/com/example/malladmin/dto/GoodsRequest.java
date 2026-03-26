package com.example.malladmin.dto;

import com.example.malladmin.enums.GoodsStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class GoodsRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String mainImage;
    private String galleryImages;
    private String description;
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal salePrice;
    private BigDecimal marketPrice;
    @NotNull
    @Min(0)
    private Integer stock;
    @Min(0)
    private Integer warningStock;
    @NotNull
    private Long categoryId;
    private String attributes;
    private String tags;
    private LocalDateTime publishTime;
    private GoodsStatus status;
}
