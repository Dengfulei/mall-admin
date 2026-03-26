package com.example.malladmin.security;

import com.example.malladmin.entity.SysUser;

public final class AuthContext {
    private static final ThreadLocal<SysUser> HOLDER = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void setUser(SysUser user) {
        HOLDER.set(user);
    }

    public static SysUser getUser() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
