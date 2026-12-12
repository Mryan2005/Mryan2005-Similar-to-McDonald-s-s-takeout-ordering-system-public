package top.takeoutorderingsystem.backend.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import top.takeoutorderingsystem.backend.pojo.*;
import top.takeoutorderingsystem.backend.pojo.dto.OrderForPay;
import top.takeoutorderingsystem.backend.service.*;

import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderInfoController {
    @Autowired
    OrderService orderService; // 假设有一个 UserService 用于处理用户数据

    @GetMapping("/watch")
    public ResponseMessage<List<OrderItem>> getOrderItemsInfo(@RequestParam Integer id,
            @RequestAttribute("customerId") int customerId) {
        orderService.requireOwner(id, customerId);
        return new ResponseMessage<>(200, "成功", orderService.getOrderItemsByOrderId(id));
    }

    @PutMapping("/pay")
    public ResponseMessage<Void> payOrder(@RequestBody OrderForPay request,
                                          @RequestAttribute("customerId") int customerId) {
        orderService.payOrder(request.getOrderId(), customerId, request.getPaymentMethod());
        return new ResponseMessage<>(200, "模拟支付成功", null);
    }
}
