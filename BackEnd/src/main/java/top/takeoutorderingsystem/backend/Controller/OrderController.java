package top.takeoutorderingsystem.backend.Controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import top.takeoutorderingsystem.backend.pojo.*;
import top.takeoutorderingsystem.backend.pojo.dto.OrderRequestDto;
import top.takeoutorderingsystem.backend.repository.MenuItemRepository;
import top.takeoutorderingsystem.backend.service.OrderService;

@RestController
@RequestMapping("/public/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orders;
    private final MenuItemRepository menu;

    @PostMapping("/create")
    public ResponseEntity<ResponseMessage<Order>> createOrder(@RequestBody OrderRequestDto request,
            @RequestAttribute("customerId") int customerId) {
        try {
            var order = orders.createOrder(request, customerId);
            return ResponseEntity.status(HttpStatus.CREATED).body(ResponseMessage.success(order));
        } catch (OrderService.InvalidOrder error) {
            return ResponseEntity.badRequest().body(new ResponseMessage<>(400, error.getMessage(), null));
        }
    }

    @GetMapping("/{orderId}/items")
    public List<OrderItem> getOrderItems(@PathVariable int orderId, @RequestAttribute("customerId") int customerId) {
        return orders.items(orderId, customerId);
    }

    @GetMapping("/items/{itemId}")
    public ResponseEntity<MenuItem> getMenuItem(@PathVariable int itemId) {
        return ResponseEntity.of(menu.findById(itemId));
    }

    @GetMapping("/{orderId}/details")
    public List<OrderItemDetail> getOrderDetails(@PathVariable int orderId, @RequestAttribute("customerId") int customerId) {
        return orders.receipt(orderId, customerId).items();
    }

    @GetMapping("/{orderId}")
    public OrderService.Receipt receipt(@PathVariable int orderId, @RequestAttribute("customerId") int customerId) {
        return orders.receipt(orderId, customerId);
    }
}
