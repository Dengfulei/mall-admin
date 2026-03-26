package com.example.malladmin.service;

import com.example.malladmin.dto.LoginRequest;
import com.example.malladmin.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request, String ipAddress);
}
