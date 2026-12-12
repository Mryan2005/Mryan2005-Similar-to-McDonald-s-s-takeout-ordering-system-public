package top.takeoutorderingsystem.backend.util;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import top.mryan2005.simplifiedjava.MD5;

public record PasswordHash(String value, String salt) {
    private static final SecureRandom RNG = new SecureRandom();
    private static final String PREFIX = "pbkdf2-sha256$600000$";

    public static PasswordHash create(String password) {
        if (password == null || password.isBlank()) throw new IllegalArgumentException("Password required");
        byte[] salt = new byte[16];
        RNG.nextBytes(salt);
        return new PasswordHash(derive(password, salt), Base64.getEncoder().encodeToString(salt));
    }

    public static boolean legacy(String value) {
        return value != null && value.matches("(?i)[0-9a-f]{32}");
    }

    public static boolean matches(String password, String value, String salt) {
        if (password == null || password.isBlank() || value == null || salt == null) return false;
        String candidate;
        if (legacy(value)) {
            candidate = new MD5().generateMd5Hash(password + salt).hash;
        } else if (value.startsWith(PREFIX)) {
            candidate = derive(password, Base64.getDecoder().decode(salt));
        } else {
            return false;
        }
        return MessageDigest.isEqual(value.getBytes(StandardCharsets.UTF_8), candidate.getBytes(StandardCharsets.UTF_8));
    }

    private static String derive(String password, byte[] salt) {
        var spec = new PBEKeySpec(password.toCharArray(), salt, 600_000, 256);
        try {
            byte[] key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return PREFIX + Base64.getEncoder().encodeToString(key);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        } finally {
            spec.clearPassword();
        }
    }

    @Override
    public String toString() {
        return "[redacted]";
    }
}
