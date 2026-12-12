package top.takeoutorderingsystem.backend.pojo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import top.takeoutorderingsystem.backend.exception.OrderConflict;

@Entity
@Table(name = "`order`")
@Data
public class Order {
    private static final Map<String, String> NEXT_STATUS = Map.of(
            "pending", "confirmed",
            "confirmed", "preparing",
            "preparing", "delivering",
            "delivering", "completed");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Integer userId;
    private BigDecimal totalPrice;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isPaid;
    private String paymentMethod;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<OrderItem> orderItems;

    public static Order pending(int customerId, List<OrderItem> lines) {
        if (lines == null || lines.isEmpty()) throw new IllegalArgumentException("订单不能为空");
        Order order = new Order();
        order.userId = customerId;
        order.createdAt = LocalDateTime.now();
        order.status = "pending";
        order.isPaid = false;
        lines.forEach(line -> line.setOrder(order));
        order.orderItems = lines;
        order.totalPrice = lines.stream().map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return order;
    }

    public void markPaid(String method) {
        if (!"pending".equals(status) || Boolean.TRUE.equals(isPaid)) {
            throw new OrderConflict("订单已支付或已关闭");
        }
        isPaid = true;
        paymentMethod = method;
        updatedAt = LocalDateTime.now();
    }

    public void transitionTo(String next) {
        String allowed = status == null ? null : NEXT_STATUS.get(status);
        // 未完成的订单可以取消。其余状态只能在付款后逐步推进。
        boolean advance = Boolean.TRUE.equals(isPaid) && next != null && next.equals(allowed);
        if (allowed == null || (!advance && !"cancelled".equals(next))) {
            throw new OrderConflict("订单状态已变化或尚未支付，请刷新");
        }
        status = next;
        updatedAt = LocalDateTime.now();
    }
}
