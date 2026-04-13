package com.example.malladmin.controller;

import com.example.malladmin.common.ApiResponse;
import com.example.malladmin.common.PageResponse;
import com.example.malladmin.dto.BuyerPurchasedGoodsResponse;
import com.example.malladmin.entity.Buyer;
import com.example.malladmin.enums.PermissionType;
import com.example.malladmin.security.RequiresPermission;
import com.example.malladmin.service.BuyerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/buyers")
@RequiredArgsConstructor
public class BuyerController {

    private final BuyerService buyerService;

    @GetMapping
    @RequiresPermission(PermissionType.BUYER_VIEW)
    public ApiResponse<PageResponse<Buyer>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "lastOrderTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        return ApiResponse.success(buyerService.page(keyword, page, size, sortBy, sortDirection));
    }

    @GetMapping("/by-phone")
    @RequiresPermission(PermissionType.BUYER_VIEW)
    public ApiResponse<Buyer> findByPhone(@RequestParam String phone) {
        return ApiResponse.success(buyerService.findByPhone(phone));
    }

    @GetMapping("/{id}")
    @RequiresPermission(PermissionType.BUYER_VIEW)
    public  ApiResponse<Buyer> findById(@PathVariable Long id) {
        return  ApiResponse.success(buyerService.findById(id));
    }

    @GetMapping("/{id}/goods")
    @RequiresPermission(PermissionType.BUYER_VIEW)
    public ApiResponse<List<BuyerPurchasedGoodsResponse>> purchasedGoods(@PathVariable Long id) {
        return ApiResponse.success(buyerService.purchasedGoods(id));
    }

//    @GetMapping("/{id}/count")
//    @RequiresPermission(PermissionType.BUYER_VIEW)
//    public ApiResponse<Integer>totalOrderCount (@PathVariable Long id) {
//        return ApiResponse.success(buyerService.totalOrderCount(id));
//    }

    @GetMapping("/total-order-count")
    @RequiresPermission(PermissionType.BUYER_VIEW)
    public ApiResponse<Integer>totalOrderCount (@RequestParam Long id) {
        return ApiResponse.success(buyerService.totalOrderCount(id));
    }

}
