package com.example.malladmin.dto;

import com.example.malladmin.enums.OrderDeliveryStatus;
import com.example.malladmin.enums.OrderPaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class BuyerPurchasedGoodsResponse {
    private Long buyerId;
    private String buyerName;
    private String orderNo;
    private String goodsName;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal lineAmount;
    private LocalDateTime orderTime;
    private OrderPaymentStatus paymentStatus;
    private OrderDeliveryStatus deliveryStatus;
}
