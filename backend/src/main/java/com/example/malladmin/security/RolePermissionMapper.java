package com.example.malladmin.security;

import com.example.malladmin.enums.PermissionType;
import com.example.malladmin.enums.RoleType;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public final class RolePermissionMapper {

    private RolePermissionMapper() {
    }

    public static Set<PermissionType> permissions(RoleType role) {
        if (role == null) {
            return EnumSet.noneOf(PermissionType.class);
        }
        return switch (role) {
            case ADMIN -> EnumSet.allOf(PermissionType.class);
            case PRODUCT_MANAGER -> EnumSet.of(
                    PermissionType.DASHBOARD_VIEW,
                    PermissionType.GOODS_VIEW,
                    PermissionType.GOODS_CREATE,
                    PermissionType.GOODS_EDIT,
                    PermissionType.GOODS_DELETE,
                    PermissionType.GOODS_REVIEW,
                    PermissionType.GOODS_PUBLISH,
                    PermissionType.CATEGORY_VIEW,
                    PermissionType.CATEGORY_MANAGE,
                    PermissionType.ORDER_VIEW,
                    PermissionType.ORDER_DETAIL,
                    PermissionType.BUYER_VIEW,
                    PermissionType.FILE_UPLOAD
            );
            case OPERATOR -> EnumSet.of(
                    PermissionType.DASHBOARD_VIEW,
                    PermissionType.GOODS_VIEW,
                    PermissionType.GOODS_REVIEW,
                    PermissionType.GOODS_PUBLISH,
                    PermissionType.ORDER_VIEW,
                    PermissionType.ORDER_DETAIL,
                    PermissionType.BUYER_VIEW,
                    PermissionType.SYSTEM_CONFIG_VIEW,
                    PermissionType.LOG_VIEW
            );
            case WAREHOUSE -> EnumSet.of(
                    PermissionType.DASHBOARD_VIEW,
                    PermissionType.GOODS_VIEW,
                    PermissionType.ORDER_VIEW,
                    PermissionType.ORDER_DETAIL,
                    PermissionType.ORDER_SHIP,
                    PermissionType.BUYER_VIEW
            );
        };
    }

    public static List<String> permissionCodes(RoleType role) {
        return permissions(role).stream().map(Enum::name).sorted().toList();
    }

    public static boolean hasAny(RoleType role, PermissionType[] required) {
        Set<PermissionType> permissions = permissions(role);
        return Arrays.stream(required).allMatch(permissions::contains);
    }
}
