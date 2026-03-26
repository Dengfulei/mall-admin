package com.example.malladmin.security;

import com.example.malladmin.entity.SysUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtTokenProvider {

    // 使用默认值是为了在 IDE 资源目录偶发未加载时，项目仍然能启动用于学习调试。
    @Value("${app.jwt.secret:change-this-secret-key-change-this-secret-key}")
    private String secret;

    @Value("${app.jwt.expire-hours:12}")
    private long expireHours;

    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        // SecretKey 只初始化一次，后面签发和解析 token 都复用这个密钥。
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String createToken(SysUser user) {
        Instant now = Instant.now();
        // token 里放入用户名、用户 ID、角色和过期时间。
        // 后续每个受保护接口都会从 token 中解析出这些信息。
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("uid", user.getId())
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expireHours * 3600)))
                .signWith(secretKey)
                .compact();
    }

    public Claims parse(String token) {
        // 解析时会自动校验签名，签名不对或过期都会抛异常。
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
    }
}
