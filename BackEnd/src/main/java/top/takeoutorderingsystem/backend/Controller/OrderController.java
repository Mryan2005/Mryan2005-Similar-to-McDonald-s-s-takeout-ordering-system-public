package top.takeoutorderingsystem.backend.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.takeoutorderingsystem.backend.pojo.dto.OrderRequestDto;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;
import top.takeoutorderingsystem.backend.service.OrderService;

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
}