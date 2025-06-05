// top.takeoutorderingsystem.backend.pojo.OrderItem.java
package top.takeoutorderingsystem.backend.pojo;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @JsonBackReference // 防止序列化时无限循环
    private Order order;

    @Column(name = "item_id") // 明确映射到数据库的 item_id 列
    private Integer productId;
    private BigDecimal purchasePrice;
    private Integer quantity;
    private BigDecimal subtotal;
    @Column(name = "items") // 明确映射到数据库的 items 列
    private String productType; // "single" or "combo" (对应前端的 items 字段)
}