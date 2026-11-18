package com.example.malladmin.controller;

import com.example.malladmin.common.ApiResponse;
import com.example.malladmin.dto.ValidationRequest;
import com.example.malladmin.exception.BusinessException;
import com.example.malladmin.test.Validators;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
public class ValidationController {

    private final Validators validators;

    @PostMapping("/validate")
    public ApiResponse<Void> validate(@Valid @RequestBody ValidationRequest request) {
        try {
            validators.validate(request.getEmail(), request.getPassword(), request.getName());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ex.getMessage());
        }
        return ApiResponse.success("校验通过", null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleUnreadableRequest() {
        return ApiResponse.failure("请提供有效的 JSON 请求体");
    }
}
