package top.takeoutorderingsystem.backend.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import top.takeoutorderingsystem.backend.pojo.Employee;
import top.takeoutorderingsystem.backend.repository.EmployeeRepository;

@Component
public class JwtUtil {
    private static final String AUDIENCE = "employee";
    private final Key key;
    private final JwtParser parser;
    private final long expiration;
    private final EmployeeRepository accounts;

    public JwtUtil(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration}") long expiration,
                   EmployeeRepository accounts) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.parser = Jwts.parserBuilder().requireAudience(AUDIENCE).setSigningKey(key).build();
        this.expiration = expiration;
        this.accounts = accounts;
    }

    public long getExpiration() {
        return expiration;
    }

    // 每次改密都会重新生成随机盐，旧令牌随之失效。令牌不包含密码或盐。
    private static String revision(Employee account) {
        return java.util.UUID.nameUUIDFromBytes(account.getPassSalt().getBytes(StandardCharsets.UTF_8)).toString();
    }

    public String generateEmployeeToken(Employee account) {
        return Jwts.builder().setAudience(AUDIENCE).setSubject(String.valueOf(account.getId()))
                .claim("id", account.getId()).claim("revision", revision(account))
                .setExpiration(new Date(System.currentTimeMillis() + expiration)).signWith(key).compact();
    }

    public Employee authenticate(String token) {
        if (token == null || token.isBlank()) return null;
        try {
            Claims claims = parser.parseClaimsJws(token).getBody();
            Employee account = accounts.findById(Integer.valueOf(claims.getSubject())).orElse(null);
            if (account == null || account.getDeleted() || !revision(account).equals(claims.get("revision"))
                    || !Integer.valueOf(account.getId()).equals(claims.get("id"))) return null;
            return account;
        } catch (JwtException | IllegalArgumentException ex) {
            return null;
        }
    }
}
