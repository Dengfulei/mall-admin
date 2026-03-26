package com.example.malladmin.dto;

import com.example.malladmin.enums.RoleType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private Long userId;
    private String username;
    private String realName;
    private RoleType role;
    private List<String> permissions;
}
