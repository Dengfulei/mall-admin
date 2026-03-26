package com.example.malladmin.controller;

import com.example.malladmin.common.ApiResponse;
import com.example.malladmin.entity.OperationLog;
import com.example.malladmin.entity.SystemConfig;
import com.example.malladmin.enums.PermissionType;
import com.example.malladmin.security.PermissionUtils;
import com.example.malladmin.security.RequiresPermission;
import com.example.malladmin.service.SystemConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system")
@RequiredArgsConstructor
public class SystemController {

    private final SystemConfigService systemConfigService;

    @GetMapping("/configs")
    @RequiresPermission(PermissionType.SYSTEM_CONFIG_VIEW)
    public ApiResponse<List<SystemConfig>> configs() {
        return ApiResponse.success(systemConfigService.listConfigs());
    }

    @PostMapping("/configs")
    @RequiresPermission(PermissionType.SYSTEM_CONFIG_EDIT)
    public ApiResponse<SystemConfig> saveConfig(@RequestBody Map<String, String> payload) {
        return ApiResponse.success("保存成功",
                systemConfigService.save(payload.get("key"), payload.get("value"), payload.get("description")));
    }

    @GetMapping("/logs")
    @RequiresPermission(PermissionType.LOG_VIEW)
    public ApiResponse<List<OperationLog>> logs(
            @RequestParam(required = false) String username,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        return ApiResponse.success(systemConfigService.listLogs(username, sortBy, sortDirection));
    }

    @GetMapping("/profile")
    public ApiResponse<Map<String, Object>> profile() {
        Map<String, Object> result = new HashMap<>();
        result.put("appName", "商品后台管理系统");
        result.put("version", "1.0.0");
        result.put("permissions", PermissionUtils.currentPermissions().stream().map(Enum::name).sorted().toList());
        return ApiResponse.success(result);
    }
}
