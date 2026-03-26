package com.example.malladmin.security;

import com.example.malladmin.entity.SysUser;
import com.example.malladmin.enums.PermissionType;
import com.example.malladmin.exception.BusinessException;
import com.example.malladmin.repository.SysUserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    // 拦截器运行在 Controller 之前，用来做“是否登录”和“是否有权限”的统一校验。
    private final JwtTokenProvider jwtTokenProvider;
    private final SysUserRepository sysUserRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 静态资源等请求不会映射到 Controller 方法，这里直接放行。
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new BusinessException("未登录或登录已过期");
        }
        // Authorization: Bearer xxx 中真正的 token 是去掉前缀后的部分。
        String token = header.substring(7);
        Claims claims = jwtTokenProvider.parse(token);
        Long userId = claims.get("uid", Long.class);
        // token 解析出 uid 后，再到数据库查一次用户，避免只信任前端传来的 token 内容。
        SysUser user = sysUserRepository.findById(userId)
                .filter(SysUser::getEnabled)
                .orElseThrow(() -> new BusinessException("用户不存在或已禁用"));
        // 当前请求线程里存一份登录用户，后面的业务代码可以随时取到。
        AuthContext.setUser(user);
        checkPermission(handlerMethod, user);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 请求结束后清理 ThreadLocal，避免线程复用时串用户信息。
        AuthContext.clear();
    }

    private void checkPermission(HandlerMethod handlerMethod, SysUser user) {
        // 先看方法上有没有权限注解，没有的话再看类上。
        RequiresPermission annotation = handlerMethod.getMethodAnnotation(RequiresPermission.class);
        if (annotation == null) {
            annotation = handlerMethod.getBeanType().getAnnotation(RequiresPermission.class);
        }
        if (annotation == null) {
            return;
        }
        PermissionType[] required = annotation.value();
        // 当前项目里权限是“角色 -> 权限点”的代码映射关系。
        if (!RolePermissionMapper.hasAny(user.getRole(), required)) {
            throw new BusinessException("无权限访问该资源: " + Arrays.toString(required));
        }
    }
}
