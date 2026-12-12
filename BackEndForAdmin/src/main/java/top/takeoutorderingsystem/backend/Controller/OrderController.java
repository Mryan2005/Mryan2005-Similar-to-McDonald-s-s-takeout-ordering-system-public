package top.takeoutorderingsystem.backend.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.OrderAndItsItem;
import top.takeoutorderingsystem.backend.service.OrderService;
import top.takeoutorderingsystem.backend.pojo.dto.OrderDTO;
import top.takeoutorderingsystem.backend.pojo.dto.OrderCreateRequest;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("getAll")
    public ResponseEntity<List<OrderAndItsItem>> getAllOrders() {
        List<OrderAndItsItem> orders = orderService.getAllOrderAndItsItems();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("getTop5")
    public ResponseEntity<List<OrderDTO>> getTop5Orders() {
        List<OrderDTO> orders = orderService.getTop5Orders();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Integer id) {
        return orderService.getOrderById(id)
                .map(order -> ResponseEntity.ok(order))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderDTO>> getOrdersByUserId(@PathVariable Integer userId) {
        List<OrderDTO> orders = orderService.getOrdersByUserId(userId);
        return ResponseEntity.ok(orders);
    }

//    @PostMapping("/create")
//    public ResponseEntity<OrderDTO> createOrder(@Valid @RequestBody OrderCreateRequest request) {
//        OrderDTO createdOrder = orderService.createOrder(request);
//        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
//    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderDTO> updateOrderStatus(@PathVariable Integer id, @RequestBody String status) {
        return orderService.updateOrderStatus(id, status.trim().replaceAll("^\"|\"$", ""))
                .map(order -> ResponseEntity.ok(order))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/payment")
    public ResponseEntity<OrderDTO> updatePaymentStatus(@PathVariable Integer id, @RequestBody Boolean isPaid) {
        return orderService.updatePaymentStatus(id, isPaid)
                .map(order -> ResponseEntity.ok(order))
                .orElse(ResponseEntity.notFound().build());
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
        Order updatedOrder = orderService.updateOrder(request);
        return ResponseEntity.ok(updatedOrder);
    }

    @GetMapping("/countFinshed")
    public ResponseEntity<Long> countFinshedOrders() {
        Long count = orderService.countFinshedOrders();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/countTodayFinshed")
    public ResponseEntity<Double> countTodayFinshedOrders() {
        Double res = orderService.countTodayFinshedOrders();
        return ResponseEntity.ok(res);
    }
}
