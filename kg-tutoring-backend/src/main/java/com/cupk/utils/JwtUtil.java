package com.cupk.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

/**
 * JWT 工具类 —— 生成和校验 Token
 */
@Component
public class JwtUtil {

    private final SecretKey key;
    private final long expiration;

    public JwtUtil(
            @Value("${jwt.secret:}") String secret,
            @Value("${jwt.expiration:86400000}") long expiration
    ) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException(
                    "jwt.secret 未配置，请通过环境变量 JWT_SECRET 或 application-local.properties 设置（可用 openssl rand -base64 48 生成）");
        }
        final byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(secret.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("jwt.secret 不是合法的 Base64 字符串", e);
        }
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException(
                    "jwt.secret 解码后长度不足 32 字节（HS256 至少需要 256 bit），当前为 " + keyBytes.length + " 字节");
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.expiration = expiration;
    }

    /**
     * 生成 token
     */
    public String generateToken(Integer userId, String username, String role) {
        return Jwts.builder()
                .setId(String.valueOf(userId))
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    /**
     * 解析 token
     */
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 校验 token 是否有效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
