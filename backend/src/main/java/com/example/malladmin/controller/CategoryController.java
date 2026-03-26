package com.example.malladmin.controller;

import com.example.malladmin.common.ApiResponse;
import com.example.malladmin.dto.CategoryRequest;
import com.example.malladmin.entity.Category;
import com.example.malladmin.enums.PermissionType;
import com.example.malladmin.security.RequiresPermission;
import com.example.malladmin.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @RequiresPermission(PermissionType.CATEGORY_VIEW)
    public ApiResponse<List<Category>> list() {
        return ApiResponse.success(categoryService.list());
    }

    @PostMapping
    @RequiresPermission(PermissionType.CATEGORY_MANAGE)
    public ApiResponse<Category> create(@Valid @RequestBody CategoryRequest request) {
        return ApiResponse.success("创建成功", categoryService.create(request));
    }

    @PutMapping("/{id}")
    @RequiresPermission(PermissionType.CATEGORY_MANAGE)
    public ApiResponse<Category> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return ApiResponse.success("更新成功", categoryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(PermissionType.CATEGORY_MANAGE)
    public ApiResponse<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}
