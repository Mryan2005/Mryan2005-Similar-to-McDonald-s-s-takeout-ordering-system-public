package top.takeoutorderingsystem.backend.Initializer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.repository.OrderRepository;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class OrderInitializer {

    @Autowired
    private OrderRepository orderRepository;

    @PostConstruct
    @Transactional
    public void insertDefaultOrders() {
        insertOrder(1, 101, List.of(
                        new Order.Item(1, 2),
                        new Order.Item(2, 1)
                ), new BigDecimal("39.99"), "已完成", LocalDateTime.of(2025, 6, 5, 12, 0, 0),
                null, true, "信用卡");

        insertOrder(2, 102, List.of(
                        new Order.Item(3, 3),
                        new Order.Item(4, 2)
                ), new BigDecimal("59.99"), "待支付", LocalDateTime.of(2025, 6, 6, 18, 30, 0),
                null, false, "支付宝");

        insertOrder(3, 103, List.of(
                        new Order.Item(5, 1),
                        new Order.Item(6, 4)
                ), new BigDecimal("79.99"), "已取消", LocalDateTime.of(2025, 6, 7, 11, 45, 0),
                null, false, null);
    }

    private void insertOrder(Integer id, Integer userId, List<Order.Item> items,
                             BigDecimal totalPrice, String status, LocalDateTime createdAt,
                             LocalDateTime updatedAt, Boolean isPaid, String paymentMethod) {
        orderRepository.findById(id).ifPresentOrElse(
                existingOrder -> System.out.println("订单 " + id + " 已存在，无需插入"),
                () -> {
                    Order order = new Order(id, userId, items, totalPrice, status, createdAt, updatedAt, isPaid, paymentMethod);
                    orderRepository.save(order);
                    System.out.println("订单 " + id + " 已插入");
                }
        );
    }
}