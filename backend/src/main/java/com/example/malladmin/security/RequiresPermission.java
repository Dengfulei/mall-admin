package com.example.malladmin.security;

import com.example.malladmin.enums.PermissionType;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermission {
    PermissionType[] value();
}
