package com.example.malladmin.controller;

import com.example.malladmin.common.ApiResponse;
import com.example.malladmin.common.PageResponse;
import com.example.malladmin.dto.GoodsRequest;
import com.example.malladmin.dto.GoodsReviewRequest;
import com.example.malladmin.entity.Goods;
import com.example.malladmin.enums.GoodsStatus;
import com.example.malladmin.enums.PermissionType;
import com.example.malladmin.security.RequiresPermission;
import com.example.malladmin.service.GoodsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/goods")
@RequiredArgsConstructor
public class GoodsController {

    private final GoodsService goodsService;

    @GetMapping
    @RequiresPermission(PermissionType.GOODS_VIEW)
    public ApiResponse<PageResponse<Goods>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) GoodsStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        return ApiResponse.success(goodsService.page(keyword, categoryId, status, page, size, sortBy, sortDirection));
    }

    @PostMapping
    @RequiresPermission(PermissionType.GOODS_CREATE)
    public ApiResponse<Goods> create(@Valid @RequestBody GoodsRequest request) {
        return ApiResponse.success("创建成功", goodsService.create(request));
    }

    @PutMapping("/{id}")
    @RequiresPermission(PermissionType.GOODS_EDIT)
    public ApiResponse<Goods> update(@PathVariable Long id, @Valid @RequestBody GoodsRequest request) {
        return ApiResponse.success("更新成功", goodsService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(PermissionType.GOODS_DELETE)
    public ApiResponse<Void> delete(@PathVariable Long id) {
        goodsService.delete(id);
        return ApiResponse.success("删除成功", null);
    }

    @PostMapping("/{id}/review")
    @RequiresPermission(PermissionType.GOODS_REVIEW)
    public ApiResponse<Goods> review(@PathVariable Long id, @Valid @RequestBody GoodsReviewRequest request) {
        return ApiResponse.success("审核成功", goodsService.review(id, request));
    }

    @PostMapping("/{id}/toggle-status")
    @RequiresPermission(PermissionType.GOODS_PUBLISH)
    public ApiResponse<Goods> toggleStatus(@PathVariable Long id) {
        return ApiResponse.success("状态更新成功", goodsService.toggleStatus(id));
    }
}
