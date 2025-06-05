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
import top.takeoutorderingsystem.backend.service.OrderService;
import top.takeoutorderingsystem.backend.service.UserService;

@RestController
@RequestMapping("/order")
public class OrderInfoController {
    @Autowired
    OrderService orderService; // 假设有一个 UserService 用于处理用户数据

    // 1. 获取用户信息
    @GetMapping("/watch")
    public ResponseMessage<List<OrderItems>> getOrderItemsInfo(@RequestParam Integer id) {
        List<OrderItems> orderItems = orderService.getInfo(id);
        return ResponseMessage.success(orderItems);
    }

}
