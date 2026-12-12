package top.takeoutorderingsystem.backend.Controller;

import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.OrderAndItsItem;
import top.takeoutorderingsystem.backend.service.OrderService;
import top.takeoutorderingsystem.backend.pojo.dto.OrderDTO;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    @GetMapping("getAll")
    public List<OrderAndItsItem> getAllOrders() {
        return orderService.getAllOrderAndItsItems();
    }

    @GetMapping("getTop5")
    public List<OrderDTO> getTop5Orders() {
        return orderService.getTop5Orders();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Integer id) {
        return ResponseEntity.of(orderService.getOrderById(id));
    }

    @GetMapping("/user/{userId}")
    public List<OrderDTO> getOrdersByUserId(@PathVariable Integer userId) {
        return orderService.getOrdersByUserId(userId);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderDTO> updateOrderStatus(@PathVariable Integer id, @RequestBody String status) {
        String next = status.trim().replaceAll("^\"|\"$", "");
        return ResponseEntity.ok(OrderDTO.from(orderService.updateOrderStatus(id, next)));
    }

    @PutMapping("/{id}/payment")
    public OrderDTO updatePaymentStatus(@PathVariable Integer id, @RequestBody boolean isPaid) {
        return orderService.updatePaymentStatus(id, isPaid);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Integer id) {
        if (orderService.deleteOrder(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/order/edit")
    public ResponseEntity<Order> updateOrder(@Valid @RequestBody Order request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(request.getId(), request.getStatus()));
    }

    // 旧版客户端依赖这两个路径的拼写。
    @GetMapping("/countFinshed")
    public long completedCount() {
        return orderService.completedCount();
    }

    @GetMapping("/countTodayFinshed")
    public BigDecimal todaySales() {
        return orderService.salesOn(LocalDate.now());
    }
}
