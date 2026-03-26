package com.example.malladmin.controller;

import com.example.malladmin.common.ApiResponse;
import com.example.malladmin.common.PageResponse;
import com.example.malladmin.dto.OrderShipmentRequest;
import com.example.malladmin.entity.Order;
import com.example.malladmin.enums.OrderDeliveryStatus;
import com.example.malladmin.enums.OrderPaymentStatus;
import com.example.malladmin.enums.PermissionType;
import com.example.malladmin.security.RequiresPermission;
import com.example.malladmin.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    @RequiresPermission(PermissionType.ORDER_VIEW)
    public ApiResponse<PageResponse<Order>> page(
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) OrderPaymentStatus paymentStatus,
            @RequestParam(required = false) OrderDeliveryStatus deliveryStatus,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "orderTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        return ApiResponse.success(orderService.page(orderNo, paymentStatus, deliveryStatus, page, size, sortBy, sortDirection));
    }

    @GetMapping("/{id}")
    @RequiresPermission(PermissionType.ORDER_DETAIL)
    public ApiResponse<Order> detail(@PathVariable Long id) {
        return ApiResponse.success(orderService.detail(id));
    }

    @PostMapping("/{id}/ship")
    @RequiresPermission(PermissionType.ORDER_SHIP)
    public ApiResponse<Order> ship(@PathVariable Long id, @Valid @RequestBody OrderShipmentRequest request) {
        return ApiResponse.success("发货成功", orderService.ship(id, request));
    }
}
