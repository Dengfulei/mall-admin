package com.example.malladmin.service;

import com.example.malladmin.dto.UserRequest;
import com.example.malladmin.entity.SysUser;

import java.util.List;

public interface UserService {
    List<SysUser> list();
    SysUser create(UserRequest request);
    SysUser update(Long id, UserRequest request);
    void toggleEnabled(Long id);
}
