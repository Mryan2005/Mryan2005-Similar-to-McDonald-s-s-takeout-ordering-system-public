package top.takeoutorderingsystem.backend.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import top.takeoutorderingsystem.backend.pojo.*;
import top.takeoutorderingsystem.backend.service.DiscountService;
import top.takeoutorderingsystem.backend.service.MenuService;

import java.util.List;

import org.springframework.web.bind.annotation.RestController;
import top.takeoutorderingsystem.backend.service.UserService;

@RestController
@RequestMapping("/user") // 为用户相关API设置一个基础路径
public class UserInfoController {

    @Autowired
    private UserService userService; // 假设有一个 UserService 用于处理用户数据

    // 1. 获取用户信息
    @GetMapping("/info")
    public ResponseMessage<User> getUserInfo(@RequestParam Integer uid) {
        User userInfo = userService.getUserInfo(uid);
        return ResponseMessage.success(userInfo);
    }

    // 2. 获取用户的订单历史（可选，示例扩展）
    @GetMapping("/order/select")
    public ResponseMessage<Order> getUserOrders(@RequestParam Integer uid) {
        List<Order> orders = userService.getUserOrders(uid);
        return ResponseMessage.success(orders);
    }
}