package top.mryan2005.takeoutorderingsystem.Mods;
import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * 订单数据模型
 */
public class Order {
    private String id;     // 订单ID
    private Integer userId;
    private String status;         // 订单状态：1待付款 2待发货 3待收货 4已完成 5已取消
    private double totalPrice; // 总金额（单位：元）
    private int itemCount;      // 商品总数
    private String createdAt;  // 订单创建时间
    private String updatedAt;  // 订单更新时间

    // Getter & Setter 方法
    public String getOrderId() {
        return id;
    }

    public void setOrderId(String orderId) {
        this.id = orderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getTotalAmount() {
        return totalPrice;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalPrice = totalAmount;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public String getCreateTime() {
        return createdAt;
    }

    public void setCreateTime(String createTime) {
        this.createdAt = createTime;
    }

    public String getUpdateTime() {
        return updatedAt;
    }

    public void setUpdateTime(String updateTime) {
        this.updatedAt = updateTime;
    }

    @NonNull
    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + id + '\'' +
                ", status=" + status +
                ", totalAmount=" + totalPrice +
                ", itemCount=" + itemCount +
                ", createTime='" + createdAt + '\'' +
                ", updateTime='" + updatedAt + '\'' +
                '}';
    }
}