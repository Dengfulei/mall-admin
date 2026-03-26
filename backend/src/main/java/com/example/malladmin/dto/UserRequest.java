package com.example.malladmin.dto;

import com.example.malladmin.enums.RoleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserRequest {
    @NotBlank
    private String username;
    private String password;
    @NotBlank
    private String realName;
    @NotNull
    private RoleType role;
    private Boolean enabled;
}
