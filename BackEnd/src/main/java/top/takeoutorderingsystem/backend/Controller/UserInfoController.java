package top.takeoutorderingsystem.backend.Controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import top.takeoutorderingsystem.backend.pojo.*;
import top.takeoutorderingsystem.backend.service.DiscountService;
import top.takeoutorderingsystem.backend.service.MenuService;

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

    // 2. 获取用户的订单历史（可选，示例扩展）
    @GetMapping("/order/select")
    public ResponseMessage<Order> getUserOrders(@RequestParam Integer uid) {
        List<Order> orders = userService.getUserOrders(uid);
        return ResponseMessage.success(orders);
    }
}