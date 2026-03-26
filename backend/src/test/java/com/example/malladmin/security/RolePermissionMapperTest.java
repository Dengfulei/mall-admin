package com.example.malladmin.security;

import com.example.malladmin.enums.PermissionType;
import com.example.malladmin.enums.RoleType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RolePermissionMapperTest {

    @Test
    void adminShouldContainAllPermissions() {
        assertTrue(RolePermissionMapper.permissions(RoleType.ADMIN).contains(PermissionType.USER_MANAGE));
        assertTrue(RolePermissionMapper.permissions(RoleType.ADMIN).contains(PermissionType.FILE_UPLOAD));
    }

    @Test
    void warehouseShouldNotContainUserManagePermission() {
        assertFalse(RolePermissionMapper.permissions(RoleType.WAREHOUSE).contains(PermissionType.USER_MANAGE));
        assertTrue(RolePermissionMapper.permissions(RoleType.WAREHOUSE).contains(PermissionType.ORDER_SHIP));
    }
}
