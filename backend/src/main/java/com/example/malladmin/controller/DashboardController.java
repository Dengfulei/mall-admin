package com.example.malladmin.controller;

import com.example.malladmin.common.ApiResponse;
import com.example.malladmin.dto.DashboardResponse;
import com.example.malladmin.enums.PermissionType;
import com.example.malladmin.security.RequiresPermission;
import com.example.malladmin.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/overview")
    @RequiresPermission(PermissionType.DASHBOARD_VIEW)
    public ApiResponse<DashboardResponse> overview() {
        return ApiResponse.success(dashboardService.getOverview());
    }
}
