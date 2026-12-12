package top.takeoutorderingsystem.backend.Controller;

import top.takeoutorderingsystem.backend.util.PasswordHash;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import top.takeoutorderingsystem.backend.exception.UserNotFound;
import top.takeoutorderingsystem.backend.exception.unAbleToSendEmail;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;
import top.takeoutorderingsystem.backend.pojo.User;
import top.takeoutorderingsystem.backend.pojo.dto.UserDto;
import top.takeoutorderingsystem.backend.pojo.dto.UserDtoForLogin;
import top.takeoutorderingsystem.backend.pojo.dto.UserForReturn;
import top.takeoutorderingsystem.backend.service.EmailService;
import top.takeoutorderingsystem.backend.service.IUserService;
import top.takeoutorderingsystem.backend.util.JwtUtil;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
public class FrontDeskLoginController {
    @Autowired
    IUserService userService;

    @Autowired
    JwtUtil jwtUtil;

    @Autowired
    private EmailService emailService;

    @PostMapping("/auth/register")
    public ResponseMessage<User> register(@Validated @RequestBody UserDto userDto) {
        User userNew = new User();
        PasswordHash hash1 = PasswordHash.create(userDto.getPassword());
        BeanUtils.copyProperties(userDto, userNew);
        userNew.setPassSalt(hash1.salt());
        userNew.setPassword(hash1.value());
        userNew.setCreatedAt(Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        userNew.setName(userDto.getUsername());
        return userService.add(userNew);
    }

    @PostMapping("/auth/login")
    public ResponseMessage<?> login(@Validated @RequestBody UserDtoForLogin userDto) {
        User user = null;
        if (userDto.getUsername() == null && userDto.getPhone() == null) {
            return new ResponseMessage<>(400, "用户名或手机号不能为空", null);
        } else if (userDto.getUsername() != null) {
            user = userService.find(userDto.getUsername());
            if (user == null) {
                return new ResponseMessage<>(401, "用户名或密码错误", null);
            }
        } else if (userDto.getPhone() != null) {
            // 通过手机号查找用户
            user = userService.findByPhone(userDto.getPhone());
            if (user == null) {
                return new ResponseMessage<>(401, "手机号或密码错误", null);
            }
        }
        // 生成 JWT
        if (!Integer.valueOf(0).equals(user.getDeleted()) ||
                !PasswordHash.matches(userDto.getPassword(), user.getPassword(), user.getPassSalt())) {
            return new ResponseMessage<>(401, "用户名或密码错误", null);
        }
        if (PasswordHash.legacy(user.getPassword())) {
            PasswordHash upgraded = PasswordHash.create(userDto.getPassword());
            user.setPassword(upgraded.value());
            user.setPassSalt(upgraded.salt());
            userService.changePassword(user);
        }
        String jwtToken = jwtUtil.generateToken(user.getUsername());
        Map<String, Object> data = new HashMap<>();
        UserForReturn userForReturn = new UserForReturn();
        BeanUtils.copyProperties(user, userForReturn);
        data.put("UserClass", userForReturn);
        data.put("token", jwtToken);
        data.put("expiration", jwtUtil.getEXPIRATION());
        return new ResponseMessage<>(200, "登录成功", data);
    }

    /**
     * 验证Token的有效性
     * token在header的Authorization中
     * @return
     */
    @PostMapping("/auth/validate-token")
    public ResponseMessage<?> validateToken(@RequestHeader("Authorization") String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return new ResponseMessage<>(401, "Authorization头无效或缺失", null);
        }
        String token = authorizationHeader.substring(7); // 去掉 "Bearer " 前缀
        if (token.isEmpty()) {
            return new ResponseMessage<>(401, "Token不能为空", null);
        }
        String username = jwtUtil.getUsername(token);
        if (username == null) {
            return new ResponseMessage<>(401, "无效的Token", null);
        } else if (!JwtUtil.validateToken(token)) {
            return new ResponseMessage<>(401, "Token验证失败", null);
        } else if (!Integer.valueOf(0).equals(userService.find(username).getDeleted())) {
            throw new UserNotFound("用户不存在");
        }
        User user = userService.find(username);
        UserForReturn userForReturn = new UserForReturn();
        BeanUtils.copyProperties(user, userForReturn);
        Map<String, Object> data = new HashMap<>();
        data.put("UserClass", userForReturn);
        return new ResponseMessage<>(200, "Token有效", data);
    }

    @GetMapping("/auth/refreshToken")
    public ResponseMessage<?> refreshToken(@RequestBody Map<String, String> requestBody) {
        String token = requestBody.get("token");
        if (token == null || token.isEmpty()) {
            return new ResponseMessage<>(401, "Token不能为空", null);
        }
        String username = jwtUtil.getUsername(token);
        if (username == null) {
            return new ResponseMessage<>(401, "无效的Token", null);
        } else if (!JwtUtil.validateToken(token)) {
            return new ResponseMessage<>(401, "Token验证失败", null);
        } else if (!Integer.valueOf(0).equals(userService.find(username).getDeleted())) {
            throw new UserNotFound("用户不存在");
        }
        String newToken = jwtUtil.generateToken(username);
        Map<String, Object> data = new HashMap<>();
        data.put("token", newToken);
        data.put("expiration", jwtUtil.getEXPIRATION());
        data.put("username", username);
        return new ResponseMessage<>(200, "Token刷新成功", data);
    }

    @PostMapping("/auth/sendVerificationCode")
    public ResponseMessage<?> sendVerificationCode(@RequestBody Map<String, String> requestBody) {
        String email = requestBody.get("email");
        if (email == null || email.isEmpty()) {
            return new ResponseMessage<>(400, "邮箱不能为空", null);
        }
        String to = email;
        String subject = "网站密码找回";
        String code = emailService.sendVerificationCode();
        String text = "您的验证码是: " + code + "，请勿泄露给他人。如非本人操作，请忽略此邮件。";
        emailService.sendSimpleEmail(to, subject, text);
        if (code == null) {
            throw new unAbleToSendEmail("验证码发送失败，请稍后重试");
        }
        Map<String, Object> data = new HashMap<>();
        return new ResponseMessage<>(200, "验证码发送成功，请检查您的邮箱", data);
    }

    @PostMapping("/auth/logout")
    public ResponseMessage<?> logout() {
        // 前端删除本地存储的Token即可
        return new ResponseMessage<>(200, "登出成功", null);
    }
}
