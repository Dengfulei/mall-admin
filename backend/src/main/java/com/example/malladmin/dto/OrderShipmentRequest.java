package com.example.malladmin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OrderShipmentRequest {
    @NotBlank
    private String logisticsCompany;
    @NotBlank
    private String logisticsNo;
}
