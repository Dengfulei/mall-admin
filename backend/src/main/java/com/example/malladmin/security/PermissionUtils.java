package com.example.malladmin.security;

import com.example.malladmin.entity.SysUser;
import com.example.malladmin.enums.PermissionType;
import com.example.malladmin.exception.BusinessException;

import java.util.Set;

public final class PermissionUtils {

    private PermissionUtils() {
    }

    public static Set<PermissionType> currentPermissions() {
        SysUser user = AuthContext.getUser();
        if (user == null) {
            throw new BusinessException("未登录或登录已过期");
        }
        return RolePermissionMapper.permissions(user.getRole());
    }
}
