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
    @JsonBackReference
    private Order order;

    @Column(name = "item_id")
    private Integer productId;

    // 保留成交时的商品信息，避免商品修改或下架后历史订单发生变化。
    private String productName;
    private String imageUrl;
    private BigDecimal purchasePrice;
    private Integer quantity;
    private BigDecimal subtotal;

    @Column(name = "items")
    private String productType; // "single" or "combo"

    // 获取商品ID的方法
    public Integer getMenuItemId() {
        return this.productId != null ? Integer.valueOf(this.productId.toString()) : null;
    }

    // 设置商品ID的方法
    public void setMenuItemId(Integer productId) {
        this.productId = productId;
    }
}