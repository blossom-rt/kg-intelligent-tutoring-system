package com.cupk.utils;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * JwtUtil 纯单元测试（密钥校验与 token 生成/解析往返）
 */
class JwtUtilTest {

    private static String base64OfBytes(int length, byte fill) {
        byte[] bytes = new byte[length];
        for (int i = 0; i < length; i++) {
            bytes[i] = (byte) (fill + i);
        }
        return Base64.getEncoder().encodeToString(bytes);
    }

    @Test
    void rejectsNullOrBlankSecret() {
        assertThatThrownBy(() -> new JwtUtil(null, 86400000L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("jwt.secret");
        assertThatThrownBy(() -> new JwtUtil("", 86400000L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("jwt.secret");
        assertThatThrownBy(() -> new JwtUtil("   ", 86400000L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("jwt.secret");
    }

    @Test
    void rejectsInvalidBase64Secret() {
        assertThatThrownBy(() -> new JwtUtil("not-valid-base64!!!", 86400000L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Base64");
    }

    @Test
    void rejectsSecretShorterThan32Bytes() {
        String secret16 = base64OfBytes(16, (byte) 1);
        String secret31 = base64OfBytes(31, (byte) 2);

        assertThatThrownBy(() -> new JwtUtil(secret16, 86400000L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("32");
        assertThatThrownBy(() -> new JwtUtil(secret31, 86400000L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("32");
    }

    @Test
    void generatesAndParsesTokenWithValidSecret() {
        String secret32 = base64OfBytes(32, (byte) 10);
        String secret48WithWhitespace = "  " + base64OfBytes(48, (byte) 20) + "\n";

        for (String secret : new String[]{secret32, secret48WithWhitespace}) {
            JwtUtil jwtUtil = new JwtUtil(secret, 86400000L);
            String token = jwtUtil.generateToken(42, "alice", "student");

            assertThat(jwtUtil.validateToken(token)).isTrue();
            Claims claims = jwtUtil.parseToken(token);
            assertThat(claims.getId()).isEqualTo("42");
            assertThat(claims.getSubject()).isEqualTo("alice");
            assertThat(claims.get("role", String.class)).isEqualTo("student");
        }
    }

    @Test
    void rejectsTamperedOrWrongKeyToken() {
        JwtUtil issuer = new JwtUtil(base64OfBytes(48, (byte) 30), 86400000L);
        JwtUtil other = new JwtUtil(base64OfBytes(48, (byte) 60), 86400000L);

        String token = issuer.generateToken(7, "bob", "teacher");
        String[] parts = token.split("\\.");
        assertThat(parts).hasSize(3);
        String tamperedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"admin\",\"role\":\"admin\"}".getBytes(StandardCharsets.UTF_8));
        String tampered = parts[0] + "." + tamperedPayload + "." + parts[2];

        assertThat(issuer.validateToken(tampered)).isFalse();
        assertThat(other.validateToken(token)).isFalse();
    }
}
