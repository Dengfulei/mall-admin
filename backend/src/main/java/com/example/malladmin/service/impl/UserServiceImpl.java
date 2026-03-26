package com.example.malladmin.service.impl;

import com.example.malladmin.dto.UserRequest;
import com.example.malladmin.entity.SysUser;
import com.example.malladmin.enums.OperationType;
import com.example.malladmin.exception.BusinessException;
import com.example.malladmin.repository.SysUserRepository;
import com.example.malladmin.security.AuthContext;
import com.example.malladmin.service.OperationLogService;
import com.example.malladmin.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserRepository sysUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final OperationLogService operationLogService;

    @Override
    public List<SysUser> list() {
        return sysUserRepository.findAll();
    }

    @Override
    public SysUser create(UserRequest request) {
        sysUserRepository.findByUsername(request.getUsername()).ifPresent(user -> {
            throw new BusinessException("用户名已存在");
        });
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(Optional.ofNullable(request.getPassword()).orElse("123456")));
        user.setRealName(request.getRealName());
        user.setRole(request.getRole());
        user.setEnabled(Optional.ofNullable(request.getEnabled()).orElse(Boolean.TRUE));
        SysUser saved = sysUserRepository.save(user);
        operationLogService.log(AuthContext.getUser().getUsername(), OperationType.USER_CREATE, "创建用户:" + saved.getUsername(), null);
        return saved;
    }

    @Override
    public SysUser update(Long id, UserRequest request) {
        SysUser user = sysUserRepository.findById(id).orElseThrow(() -> new BusinessException("用户不存在"));
        user.setRealName(request.getRealName());
        user.setRole(request.getRole());
        user.setEnabled(Optional.ofNullable(request.getEnabled()).orElse(Boolean.TRUE));
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        SysUser saved = sysUserRepository.save(user);
        operationLogService.log(AuthContext.getUser().getUsername(), OperationType.USER_UPDATE, "更新用户:" + saved.getUsername(), null);
        return saved;
    }

    @Override
    public void toggleEnabled(Long id) {
        SysUser user = sysUserRepository.findById(id).orElseThrow(() -> new BusinessException("用户不存在"));
        user.setEnabled(!user.getEnabled());
        sysUserRepository.save(user);
        operationLogService.log(AuthContext.getUser().getUsername(), OperationType.USER_UPDATE, "切换用户状态:" + user.getUsername(), null);
    }
}
