package com.example.malladmin.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidationRequest {

    @NotNull(message = "不能为空")
    private String email;

    @NotNull(message = "不能为空")
    private String password;

    @NotNull(message = "不能为空")
    private String name;
}
