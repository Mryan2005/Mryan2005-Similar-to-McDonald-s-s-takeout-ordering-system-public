package top.takeoutorderingsystem.backend.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import top.takeoutorderingsystem.backend.pojo.*;
import top.takeoutorderingsystem.backend.pojo.dto.OrderRequestDto;
import top.takeoutorderingsystem.backend.service.OrderService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/public/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/create")
    public ResponseEntity<ResponseMessage<Order>> createOrder(@RequestBody OrderRequestDto orderRequestDto,
            @RequestAttribute("customerId") int customerId) {
        if (orderRequestDto.getItems() == null || orderRequestDto.getItems().isEmpty()) {
            return ResponseEntity.badRequest().body(new ResponseMessage<>(400, "订单不能为空", null));
        }

        try {
            Order createdOrder = orderService.createOrder(orderRequestDto, customerId);
            return ResponseEntity.status(HttpStatus.CREATED).body(ResponseMessage.success(createdOrder));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ResponseMessage<>(400, "商品无效、已下架或数量有误", null));
        } catch (Exception e) {
            // Log the exception e
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseMessage.error("Failed to create order"));
        }
    }

    // 根据订单号获取订单商品列表
    @GetMapping("/{orderId}/items")
    public ResponseEntity<List<OrderItem>> getOrderItems(@PathVariable Integer orderId,
            @RequestAttribute("customerId") int customerId) {
        orderService.requireOwner(orderId, customerId);
        List<OrderItem> items = orderService.getOrderItemsByOrderId(orderId);
        return ResponseEntity.ok(items);
    }

    // 根据商品编号获取商品详情
    @GetMapping("/items/{itemId}")
    public ResponseEntity<MenuItem> getMenuItem(@PathVariable Integer itemId) {
        Optional<MenuItem> item = orderService.getMenuItemById(itemId);
        return item.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 根据订单号获取订单商品及商品详情
    @GetMapping("/{orderId}/details")
    public ResponseEntity<List<OrderItemDetail>> getOrderDetails(@PathVariable Integer orderId,
            @RequestAttribute("customerId") int customerId) {
        orderService.requireOwner(orderId, customerId);
        List<OrderItemDetail> details = orderService.getOrderDetails(orderId);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/{orderId}")
    public OrderService.Receipt receipt(@PathVariable int orderId, @RequestAttribute("customerId") int customerId) {
        return orderService.receipt(orderId, customerId);
    }
}
