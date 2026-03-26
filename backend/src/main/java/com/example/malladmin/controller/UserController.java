package com.example.malladmin.controller;

import com.example.malladmin.common.ApiResponse;
import com.example.malladmin.dto.UserRequest;
import com.example.malladmin.entity.SysUser;
import com.example.malladmin.enums.PermissionType;
import com.example.malladmin.security.RequiresPermission;
import com.example.malladmin.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @RequiresPermission(PermissionType.USER_VIEW)
    public ApiResponse<List<SysUser>> list() {
        return ApiResponse.success(userService.list());
    }

    @PostMapping
    @RequiresPermission(PermissionType.USER_MANAGE)
    public ApiResponse<SysUser> create(@Valid @RequestBody UserRequest request) {
        return ApiResponse.success("创建成功", userService.create(request));
    }

    @PutMapping("/{id}")
    @RequiresPermission(PermissionType.USER_MANAGE)
    public ApiResponse<SysUser> update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        return ApiResponse.success("更新成功", userService.update(id, request));
    }

    @PostMapping("/{id}/toggle-enabled")
    @RequiresPermission(PermissionType.USER_MANAGE)
    public ApiResponse<Void> toggleEnabled(@PathVariable Long id) {
        userService.toggleEnabled(id);
        return ApiResponse.success("状态更新成功", null);
    }
}
