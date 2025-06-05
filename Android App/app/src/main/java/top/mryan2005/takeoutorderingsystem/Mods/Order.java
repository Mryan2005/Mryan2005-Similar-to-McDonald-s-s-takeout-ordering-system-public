package top.mryan2005.takeoutorderingsystem.Mods;
import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * 订单数据模型
 */
public class Order {
    private String orderId;     // 订单ID
    private int status;         // 订单状态：1待付款 2待发货 3待收货 4已完成 5已取消
    private double totalAmount; // 总金额（单位：元）
    private int itemCount;      // 商品总数
    private String createTime;  // 订单创建时间
    private String updateTime;  // 订单更新时间

    // Getter & Setter 方法
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    @NonNull
    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", status=" + status +
                ", totalAmount=" + totalAmount +
                ", itemCount=" + itemCount +
                ", createTime='" + createTime + '\'' +
                ", updateTime='" + updateTime + '\'' +
                '}';
    }
}