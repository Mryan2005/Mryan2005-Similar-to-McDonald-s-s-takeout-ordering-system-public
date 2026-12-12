package top.takeoutorderingsystem.backend.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import top.takeoutorderingsystem.backend.pojo.User;
import top.takeoutorderingsystem.backend.repository.UserRepo;

@Component
public class JwtUtil {
    private static final String AUDIENCE = "customer";
    private final Key key;
    private final JwtParser parser;
    private final long expiration;
    private final UserRepo accounts;

    public JwtUtil(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration}") long expiration,
                   UserRepo accounts) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.parser = Jwts.parserBuilder().requireAudience(AUDIENCE).setSigningKey(key).build();
        this.expiration = expiration;
        this.accounts = accounts;
    }

    public long getExpiration() {
        return expiration;
    }

    // 每次改密都会重新生成随机盐，旧令牌随之失效。令牌不包含密码或盐。
    private static String revision(User account) {
        return java.util.UUID.nameUUIDFromBytes(account.getPassSalt().getBytes(StandardCharsets.UTF_8)).toString();
    }

    public String generateToken(User account) {
        return Jwts.builder().setAudience(AUDIENCE).setSubject(account.getUsername())
                .claim("id", account.getId()).claim("revision", revision(account))
                .setExpiration(new Date(System.currentTimeMillis() + expiration)).signWith(key).compact();
    }

    public User authenticate(String token) {
        if (token == null || token.isBlank()) return null;
        try {
            Claims claims = parser.parseClaimsJws(token).getBody();
            User account = accounts.findByUsername(claims.getSubject());
            if (account == null || !Integer.valueOf(0).equals(account.getDeleted()) || !revision(account).equals(claims.get("revision"))
                    || !Integer.valueOf(account.getId()).equals(claims.get("id"))) return null;
            return account;
        } catch (JwtException | IllegalArgumentException ex) {
            return null;
        }
    }
}
