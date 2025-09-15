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
    public ResponseEntity<ResponseMessage<Order>> createOrder(@RequestBody OrderRequestDto orderRequestDto) {
        if (orderRequestDto.getUserId() == null) {
            return ResponseEntity.badRequest().body(ResponseMessage.error("User ID is required"));
        }
        if (orderRequestDto.getItems() == null || orderRequestDto.getItems().isEmpty()) {
            return ResponseEntity.badRequest().body(ResponseMessage.error("Order items cannot be empty"));
        }

        try {
            Order createdOrder = orderService.createOrder(orderRequestDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(ResponseMessage.success(createdOrder));
        } catch (Exception e) {
            // Log the exception e
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseMessage.error("Failed to create order: " + e.getMessage()));
        }
    }

    // 根据订单号获取订单商品列表
    @GetMapping("/{orderId}/items")
    public ResponseEntity<List<OrderItem>> getOrderItems(@PathVariable Integer orderId) {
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
    public ResponseEntity<List<OrderItemDetail>> getOrderDetails(@PathVariable Integer orderId) {
        List<OrderItemDetail> details = orderService.getOrderDetails(orderId);
        return ResponseEntity.ok(details);
    }
}