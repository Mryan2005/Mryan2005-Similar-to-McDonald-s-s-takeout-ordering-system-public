package top.takeoutorderingsystem.backend.pojo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Table(name = "order_items")
@Entity
public class OrderItems {
    @Id
    private Integer id;
    private Integer orderId;
    private Integer itemId;
    private BigDecimal purchasePrice;
    private Integer quantity;
    private BigDecimal subtotal;
    private String items;// "combo" or "single"
    // 构造方法
    public OrderItems() {
    }

    public OrderItems(Integer id, Integer orderId, Integer itemId, BigDecimal purchasePrice, Integer quantity, BigDecimal subtotal, String items, String imageUrl, String name, String remark) {
        this.id = id;
        this.orderId = orderId;
        this.itemId = itemId;
        this.purchasePrice = purchasePrice;
        this.quantity = quantity;
        this.subtotal = subtotal;
        this.items = items;
    }

    // Getter 和 Setter 方法
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Integer getItemId() {
        return itemId;
    }

    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public String getItems() {
        return items;
    }

    public void setItems(String items) {
        this.items = items;
    }

    // toString 方法
    @Override
    public String toString() {
        return "OrderItems{" +
                "id=" + id +
                ", orderId=" + orderId +
                ", itemId=" + itemId +
                ", purchasePrice=" + purchasePrice +
                ", quantity=" + quantity +
                ", subtotal=" + subtotal +
                ", items='" + items + '\'' +
                '}';
    }
}