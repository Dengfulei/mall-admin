package com.example.malladmin.controller;

import com.example.malladmin.common.ApiResponse;
import com.example.malladmin.dto.LoginRequest;
import com.example.malladmin.dto.LoginResponse;
import com.example.malladmin.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    // Controller 只负责接收 HTTP 请求，再把业务交给 Service 处理。
    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpServletRequest) {
        // getRemoteAddr() 这里取的是当前请求来源 IP，后面会用于登录日志记录。
        return ApiResponse.success("登录成功", authService.login(request, httpServletRequest.getRemoteAddr()));
    }


}
