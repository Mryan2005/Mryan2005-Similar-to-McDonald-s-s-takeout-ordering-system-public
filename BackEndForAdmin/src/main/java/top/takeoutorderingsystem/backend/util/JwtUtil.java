package top.takeoutorderingsystem.backend.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import top.takeoutorderingsystem.backend.pojo.Employee;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration}")
    private long expiration;

    private static Key key;

    public JwtUtil(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration}") long expiration) {
        byte[] keyBytes = secret.getBytes();
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("密钥长度不足 256 位，请提供更长的密钥");
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.expiration = expiration;
    }

    // 通用令牌生成
    public String generateToken(String username) {
        return Jwts.builder()
                .setAudience("employee")
                .setSubject(username)
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    // 员工令牌生成
    public String generateEmployeeToken(Employee employee) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", employee.getId());
        claims.put("name", employee.getName());
        claims.put("phone", employee.getPhone());
        claims.put("isAdmin", employee.isAdmin());
        claims.put("language", employee.getLanguage());
        claims.put("region", employee.getRegion());

        return Jwts.builder()
                .setClaims(claims)
                .setAudience("employee")
                .setSubject(String.valueOf(employee.getId()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    // 验证令牌
    public static boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .requireAudience("employee")
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // 获取令牌中的用户名
    public String getId(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .requireAudience("employee")
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getSubject();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    // 获取令牌中的员工 ID
    public int getEmployeeId(String token) {
        Map<String, Object> claims = getTokenClaims(token);
        if (claims != null && claims.containsKey("id")) {
            return claims.get("id") == null ? -1 : (int) claims.get("id");
        } else {
            return -1;
        }
    }

    // 更新员工令牌
    public String updateEmployeeToken(String token, Employee updatedEmployee) {
        if (!validateToken(token)) {
            throw new IllegalArgumentException("无效的Token，无法更新");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("id", updatedEmployee.getId());
        claims.put("name", updatedEmployee.getName());
        claims.put("phone", updatedEmployee.getPhone());
        claims.put("isAdmin", updatedEmployee.isAdmin());
        claims.put("language", updatedEmployee.getLanguage());
        claims.put("region", updatedEmployee.getRegion());

        return Jwts.builder()
                .setClaims(claims)
                .setAudience("employee")
                .setSubject(String.valueOf(updatedEmployee.getId()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    // 获取令牌中的所有声明
    public Map<String, Object> getTokenClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .requireAudience("employee")
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    public Object getEXPIRATION() {
        return expiration;
    }
}