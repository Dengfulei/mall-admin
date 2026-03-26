package com.example.malladmin.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GoodsReviewRequest {
    @NotNull
    private Boolean approved;
    private String rejectReason;
}
