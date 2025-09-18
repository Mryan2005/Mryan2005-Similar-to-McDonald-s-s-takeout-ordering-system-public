package top.takeoutorderingsystem.backend.Controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import top.mryan2005.simplifiedjava.Hash;
import top.mryan2005.simplifiedjava.MD5;
import top.takeoutorderingsystem.backend.pojo.*;
import top.takeoutorderingsystem.backend.pojo.dto.PasswordChangeRequest;
import top.takeoutorderingsystem.backend.service.DiscountService;
import top.takeoutorderingsystem.backend.service.MenuService;

import java.util.Collections;
import java.util.List;

import top.takeoutorderingsystem.backend.service.UserService;
import top.takeoutorderingsystem.backend.util.JwtUtil;

@RestController
@RequestMapping("/user") // 为用户相关API设置一个基础路径
public class UserInfoController {

    @Autowired
    JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    // 1. 获取用户信息
    //@GetMapping("/info")
    //public ResponseMessage<User> getUserInfo(@RequestParam Integer uid) {
    //    User userInfo = userService.getUserInfo(uid);
    //    return ResponseMessage.success(userInfo);
    //}

    @GetMapping("/info")
    public ResponseMessage<User> getUserInfo(HttpServletRequest request) {
        // 1. 验证并解析Token
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return new ResponseMessage<>(401, "Authorization头无效或缺失", null);
        }

        String token = authorizationHeader.substring(7);
        if (token.isEmpty()) {
            return new ResponseMessage<>(401, "Token不能为空", null);
        }

        // 2. 获取用户信息（复用validateToken的验证逻辑）
        String username = jwtUtil.getUsername(token);
        if (username == null) {
            return new ResponseMessage<>(401, "无效的Token", null);
        }

        if (!JwtUtil.validateToken(token)) {
            return new ResponseMessage<>(401, "Token验证失败", null);
        }

        User user = userService.find(username);
        if (user == null) {
            return new ResponseMessage<>(404, "用户不存在", null);
        }

        // 3. 返回用户信息（可根据需要创建DTO过滤敏感字段）
        return new ResponseMessage<>(200, "获取用户信息成功", user);
    }

    @PutMapping("/delete")
    public ResponseEntity<?> softDeleteUser(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) Integer id) { // 可选：接收id参数
        try {
            String username = jwtUtil.getUsername(token.replace("Bearer ", ""));
            userService.softDeleteByUsername(username);
            return ResponseEntity.ok("账号已标记删除");
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    @PutMapping("/change-password")
    public ResponseMessage<String> changePassword(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestBody PasswordChangeRequest passwordChangeRequest
    ) {

        String oldPassword = passwordChangeRequest.getOldPassword();
        String newPassword = passwordChangeRequest.getNewPassword();

        // ==================== 1. Token验证阶段 ====================
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return new ResponseMessage<>(401, "Authorization头无效或缺失", null);
        }

        String token = authorizationHeader.substring(7);
        if (token.isEmpty()) {
            return new ResponseMessage<>(401, "Token不能为空", null);
        }

        if (!JwtUtil.validateToken(token)) {
            return new ResponseMessage<>(401, "Token验证失败", null);
        }

        // ==================== 2. 参数校验阶段 ====================
        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            return new ResponseMessage<>(400, "原密码不能为空", null);
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            return new ResponseMessage<>(400, "新密码不能为空", null);
        }

        if (newPassword.length() < 6) {
            return new ResponseMessage<>(400, "新密码长度至少6位", null);
        }

        // ==================== 3. 业务逻辑阶段 ====================
        try {
            String username = jwtUtil.getUsername(token);
            User user = userService.find(username);

            if (user == null) {
                return new ResponseMessage<>(404, "用户不存在", null);
            }

            // 密码验证
            MD5 md5 = new MD5();
            System.out.println(md5.generateMd5Hash(oldPassword+user.getPassSalt()).hash);
            System.out.println(user.getPassword());
            if (!user.getPassword().equals(md5.generateMd5Hash(oldPassword+user.getPassSalt()).hash)) {
                return new ResponseMessage<>(403, "原密码错误", null); // 403表示禁止访问
            }

            // 更新密码
            Hash newHash = md5.generateMd5HashPlusSalt(newPassword);
            user.setPassword(newHash.hash);
            user.setPassSalt(newHash.salt);
            userService.changePassword(user);

            return new ResponseMessage<>(200, "密码修改成功", null);

        } catch (Exception e) {
            // ==================== 4. 系统错误处理 ====================
            return new ResponseMessage<>(500, "系统内部错误", null);
        }
    }

    @GetMapping("/order/select")
    public ResponseMessage<List<Order>> getUserOrders(@RequestParam Integer uid) {
        try {
            // 1. 参数验证
            if (uid == null || uid <= 0) {
                return new ResponseMessage<>(400, "用户ID参数无效", null);
            }

            // 2. 业务逻辑处理
            System.out.println("1");
            List<Order> orders = userService.getUserOrders(uid);
            System.out.println("2");

            // 3. 空结果处理
            if (orders == null || orders.isEmpty()) {
                return ResponseMessage.success(Collections.emptyList());
            }

            return ResponseMessage.success(orders);

        } catch (Exception e) {

            // 根据异常类型返回不同的错误信息
            if (e instanceof DataAccessException) {
                return new ResponseMessage<>(500, "数据库访问异常",null);
            } else if (e instanceof IllegalArgumentException) {
                return new ResponseMessage<>(400, "参数格式错误",null);
            } else {
                return new ResponseMessage<>(500, "系统内部错误",null);
            }
        }
    }
}