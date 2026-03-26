package com.example.malladmin.service.impl;

import com.example.malladmin.dto.LoginRequest;
import com.example.malladmin.dto.LoginResponse;
import com.example.malladmin.entity.SysUser;
import com.example.malladmin.enums.OperationType;
import com.example.malladmin.exception.BusinessException;
import com.example.malladmin.repository.SysUserRepository;
import com.example.malladmin.security.JwtTokenProvider;
import com.example.malladmin.security.RolePermissionMapper;
import com.example.malladmin.service.AuthService;
import com.example.malladmin.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    // Repository 负责查库，Service 负责组织登录业务流程。
    private final SysUserRepository sysUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final OperationLogService operationLogService;

    @Override
    public LoginResponse login(LoginRequest request, String ipAddress) {
        // 第一步：按用户名查找后台用户，不存在就直接按登录失败处理。
        SysUser user = sysUserRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));
        // 第二步：校验用户状态和密码。
        // passwordEncoder.matches() 会把前端明文密码与数据库中的 BCrypt 密文做比对。
        if (!user.getEnabled() || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        // 第三步：记录登录日志，便于审计谁在什么时间从哪个 IP 登录过系统。
        operationLogService.log(user.getUsername(), OperationType.LOGIN, "用户登录", ipAddress);
        // 第四步：登录成功后返回 token、用户基本信息和权限列表给前端。
        return new LoginResponse(
                jwtTokenProvider.createToken(user),
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                user.getRole(),
                RolePermissionMapper.permissionCodes(user.getRole())
        );
    }
}
