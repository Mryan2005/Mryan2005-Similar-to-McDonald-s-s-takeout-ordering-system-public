package top.takeoutorderingsystem.backend.util;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import top.takeoutorderingsystem.backend.pojo.Employee;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class EmployeeJwtUtil {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration}")
    private long expiration;

    private Key key;

    public EmployeeJwtUtil(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration}") long expiration) {
        byte[] keyBytes = secret.getBytes();
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("密钥长度不足 256 位，请提供更长的密钥");
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.expiration = expiration;
    }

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
                .setSubject(String.valueOf(employee.getId()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    public boolean validateEmployeeToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            System.out.println("Token 无效: " + e.getMessage());
            return false;
        }
    }

    public String updateEmployeeToken(String token, Employee updatedEmployee) {
        if (!validateEmployeeToken(token)) {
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
                .setSubject(String.valueOf(updatedEmployee.getId()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    public Map<String, Object> getEmployeeTokenClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException e) {
            System.out.println("解析 Token 失败: " + e.getMessage());
            return null;
        }
    }

    public long getEXPIRATION() {
        return expiration;
    }

    public String getEmployeeId(String token) {
        Map<String, Object> claims = getEmployeeTokenClaims(token);
        if (claims != null && claims.containsKey("id")) {
            return String.valueOf(claims.get("id"));
        } else {
            throw new IllegalArgumentException("Token 中不包含员工 ID");
        }
    }
}