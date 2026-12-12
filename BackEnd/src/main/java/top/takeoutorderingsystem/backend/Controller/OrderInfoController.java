package top.takeoutorderingsystem.backend.Controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.takeoutorderingsystem.backend.pojo.*;
import top.takeoutorderingsystem.backend.pojo.dto.OrderForPay;
import top.takeoutorderingsystem.backend.service.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/order")
public class OrderInfoController {
    private final OrderService orderService;

    @GetMapping("/watch")
    public ResponseMessage<List<OrderItem>> getOrderItemsInfo(@RequestParam Integer id,
            @RequestAttribute("customerId") int customerId) {
        return new ResponseMessage<>(200, "成功", orderService.items(id, customerId));
    }

    @PutMapping("/pay")
    public ResponseMessage<Void> payOrder(@RequestBody OrderForPay request,
                                          @RequestAttribute("customerId") int customerId) {
        orderService.payOrder(request.getOrderId(), customerId, request.getPaymentMethod());
        return new ResponseMessage<>(200, "模拟支付成功", null);
    }
}
