package top.takeoutorderingsystem.backend.pojo;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "`order`") // 使用反引号避免与 MySQL 保留关键字冲突
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "orderItems") // 排除 orderItems 防止递归
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private Integer userId;

    /*
    @ElementCollection
    @CollectionTable(name = "order_items")
    private List<String> items;
     */

    private BigDecimal totalPrice;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Boolean isPaid;

    private String paymentMethod;

    /*
    // 构造方法、getter 和 setter
    public Order() {}

    public Order(Integer id, Integer userId, List<String> items, BigDecimal totalPrice, String status,
                 LocalDateTime createdAt, LocalDateTime updatedAt, Boolean isPaid, String paymentMethod) {
        this.id = id;
        this.userId = userId;
        this.items = items;
        this.totalPrice = totalPrice;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.isPaid = isPaid;
        this.paymentMethod = paymentMethod;
    }

    @Data
    @Embeddable
    public static class Item {
        private Integer productId;
        private Integer quantity;

        public Item() {}

        public Item(Integer productId, Integer quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }
     */

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems;
}