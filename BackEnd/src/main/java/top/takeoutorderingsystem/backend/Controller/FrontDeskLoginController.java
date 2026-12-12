package top.takeoutorderingsystem.backend.Controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Date;
import java.util.Map;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import top.takeoutorderingsystem.backend.pojo.*;
import top.takeoutorderingsystem.backend.pojo.dto.*;
import top.takeoutorderingsystem.backend.repository.UserRepo;
import top.takeoutorderingsystem.backend.service.PasswordRecovery;
import top.takeoutorderingsystem.backend.util.*;

@RestController
public class FrontDeskLoginController {
    @Autowired private UserRepo users;
    @Autowired private JwtUtil jwt;
    @Autowired private PasswordRecovery recovery;

    @PostMapping("/auth/register")
    public ResponseMessage<User> register(@Valid @RequestBody UserDto form) {
        String username = form.getUsername().trim();
        String phone = form.getPhone().trim();
        String email = form.getEmail() == null ? "" : form.getEmail().trim().toLowerCase(Locale.ROOT);
        if (users.findByUsername(username) != null || users.findByPhone(phone) != null
                || (!email.isEmpty() && users.findByEmail(email) != null)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "用户名、手机号或邮箱已登记");
        }
        User user = new User();
        user.setUsername(username);
        user.setName(username);
        user.setPhone(phone);
        user.setEmail(email.isEmpty() ? null : email);
        user.setCreatedAt(new Date());
        setPassword(user, credential(form.getPassword(), form.isPlainPassword()));
        return new ResponseMessage<>(200, "注册成功", users.save(user));
    }

    // 旧 Android 客户端使用原始输入，uni-app 使用预摘要。两端统一后再执行 PBKDF2。
    private String credential(String input, boolean plain) {
        if (!plain) return input;
        if (input == null || input.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "密码不能为空");
        return org.springframework.util.DigestUtils.md5DigestAsHex(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private void setPassword(User user, String password) {
        PasswordHash hash = PasswordHash.create(password);
        user.setPassSalt(hash.salt());
        user.setPassword(hash.value());
    }

    @PostMapping("/auth/login")
    public ResponseMessage<?> login(@Valid @RequestBody UserDtoForLogin form) {
        User user = form.getUsername() != null && !form.getUsername().isBlank()
                ? users.findByUsername(form.getUsername().trim())
                : form.getPhone() == null ? null : users.findByPhone(form.getPhone().trim());
        if (user == null || !Integer.valueOf(0).equals(user.getDeleted())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "账号或密码错误");
        }
        String password = credential(form.getPassword(), form.isPlainPassword());
        boolean matches = PasswordHash.matches(password, user.getPassword(), user.getPassSalt());
        if (!matches && !(form.isPlainPassword()
                && PasswordHash.matches(form.getPassword(), user.getPassword(), user.getPassSalt()))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "账号或密码错误");
        }
        if (!matches || PasswordHash.legacy(user.getPassword())) {
            setPassword(user, password);
            users.save(user);
        }
        return issue(user);
    }

    private ResponseMessage<?> issue(User user) {
        return new ResponseMessage<>(200, "成功", Map.of("UserClass", user, "username", user.getUsername(),
                "token", jwt.generateToken(user), "expiration", jwt.getExpiration()));
    }

    private User current(String auth, Map<String, String> body) {
        String token = auth != null && auth.startsWith("Bearer ") ? auth.substring(7)
                : body == null ? null : body.get("token");
        User user = jwt.authenticate(token);
        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "请重新登录");
        return user;
    }

    @PostMapping("/auth/validate-token")
    public ResponseMessage<?> validate(@RequestHeader(value = "Authorization", required = false) String auth) {
        return new ResponseMessage<>(200, "登录有效", Map.of("UserClass", current(auth, null)));
    }

    @RequestMapping(path = "/auth/refreshToken", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseMessage<?> refresh(@RequestHeader(value = "Authorization", required = false) String auth,
                                      @RequestBody(required = false) Map<String, String> body) {
        return issue(current(auth, body));
    }

    public record EmailRequest(@NotBlank @Email @Size(max = 254) String email) {}
    public record ResetRequest(@NotBlank @Email @Size(max = 254) String email,
                               @NotBlank @Pattern(regexp = "[0-9]{6}") String code,
                               @NotBlank @Size(min = 6, max = 256) String newPassword, boolean plainPassword) {}

    @PostMapping("/auth/sendVerificationCode")
    public ResponseMessage<Void> sendCode(@Valid @RequestBody EmailRequest request) {
        recovery.send(request.email().toLowerCase(Locale.ROOT));
        return new ResponseMessage<>(200, "若该邮箱已登记，验证码将在 5 分钟内有效", null);
    }

    @PostMapping("/auth/reset-password")
    public ResponseMessage<Void> reset(@Valid @RequestBody ResetRequest request) {
        recovery.reset(request.email().toLowerCase(Locale.ROOT), request.code(), credential(request.newPassword(), request.plainPassword()));
        return new ResponseMessage<>(200, "密码已重置，请重新登录", null);
    }

    @PostMapping("/auth/logout")
    public ResponseMessage<Void> logout() {
        return new ResponseMessage<>(200, "登出成功", null);
    }
}
