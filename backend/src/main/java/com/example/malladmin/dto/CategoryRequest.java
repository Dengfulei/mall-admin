package com.example.malladmin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategoryRequest {
    @NotBlank
    private String name;
    private Long parentId;
    @Min(1)
    @Max(3)
    private Integer level;
    private Integer sortOrder;
    private Boolean enabled;
}
