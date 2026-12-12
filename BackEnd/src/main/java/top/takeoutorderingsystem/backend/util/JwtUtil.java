package top.takeoutorderingsystem.backend.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
@Data
public class JwtUtil {

    @Value("${app.jwt.secret}")
    private String key;

    @Value("${app.jwt.expiration}")
    private long EXPIRATION;

    private static Key currentKey;

    public JwtUtil(@Value("${app.jwt.secret}") String secret) {
        byte[] keyBytes = secret.getBytes();
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("密钥长度不足 256 位，请提供更长的密钥");
        }
        this.currentKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(String username) {
        return Jwts.builder()
                .setAudience("customer")
                .setSubject(String.valueOf(username)) // 将用户名存储在 subject 字段
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(currentKey)
                .compact();
    }

    public String getUsername(String token) {
        try {
            JwtParser parser = Jwts.parserBuilder()
                    .requireAudience("customer")
                    .setSigningKey(currentKey)
                    .build();
            Claims claims = parser.parseClaimsJws(token).getBody();
            return claims.getSubject();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    public static boolean validateToken(String token) {
        try {
            JwtParser parser = Jwts.parserBuilder()
                    .requireAudience("customer")
                    .setSigningKey(currentKey)
                    .build();
            parser.parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}