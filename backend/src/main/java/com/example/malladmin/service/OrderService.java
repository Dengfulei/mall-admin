package com.example.malladmin.service;

import com.example.malladmin.common.PageResponse;
import com.example.malladmin.dto.OrderShipmentRequest;
import com.example.malladmin.entity.Order;
import com.example.malladmin.enums.OrderDeliveryStatus;
import com.example.malladmin.enums.OrderPaymentStatus;

public interface OrderService {
    PageResponse<Order> page(String orderNo, OrderPaymentStatus paymentStatus, OrderDeliveryStatus deliveryStatus, int page, int size, String sortBy, String sortDirection);
    Order detail(Long id);
    Order ship(Long id, OrderShipmentRequest request);
}
