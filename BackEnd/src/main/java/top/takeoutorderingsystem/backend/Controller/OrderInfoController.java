package top.takeoutorderingsystem.backend.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import top.takeoutorderingsystem.backend.pojo.*;
import top.takeoutorderingsystem.backend.pojo.dto.OrderForPay;
import top.takeoutorderingsystem.backend.service.*;

import java.util.Collections;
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
        try {
            // 1. 参数验证
            if (id == null || id <= 0) {
                return ResponseMessage.error(400);
            }

            // 2. 查询订单详情
            List<OrderItem> orderItems = orderService.getOrderItemsByOrderId(id);

            // 3. 处理空结果
            if (orderItems == null || orderItems.isEmpty()) {
                return ResponseMessage.success(Collections.emptyList());
            }

            // 4. 返回成功响应（必须传入数据参数）
            return ResponseMessage.success(orderItems);

        } catch (Exception e) {
            // 5. 使用正确的错误响应方法
            return ResponseMessage.error(500);
        }
    }

    @PutMapping("/pay")
    public ResponseMessage<String> payOrder(@RequestBody OrderForPay orderForPay,
            @RequestAttribute("customerId") int customerId) {
        /**
         * public class OrderForPay {
         *     private int orderId;
         *     private int uid;
         * }
         */
        try {
            // 1. 参数验证
            if (orderForPay == null || orderForPay.getOrderId() <= 0) {
                return ResponseMessage.error(400);
            }

            // 2. 执行支付操作
            boolean paymentResult = orderService.payOrder(orderForPay.getOrderId(), customerId);

            // 3. 根据支付结果返回响应
            if (paymentResult) {
                return ResponseMessage.success("Payment successful");
            } else {
                return ResponseMessage.error(402); // 402 Payment Required
            }
        } catch (Exception e) {
            // 4. 使用正确的错误响应方法
            return ResponseMessage.error(500);
        }
    }
}
