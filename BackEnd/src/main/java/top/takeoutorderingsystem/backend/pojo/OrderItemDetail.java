package top.takeoutorderingsystem.backend.pojo;

import java.util.Objects;

public class OrderItemDetail {
    private OrderItem orderItem;
    private MenuItem menuItem;

    // 无参构造函数
    public OrderItemDetail() {
    }

    // 全参构造函数
    public OrderItemDetail(OrderItem orderItem, MenuItem menuItem) {
        this.orderItem = orderItem;
        this.menuItem = menuItem;
    }

    // Getter for orderItem
    public OrderItem getOrderItem() {
        return orderItem;
    }

    // Setter for orderItem
    public void setOrderItem(OrderItem orderItem) {
        this.orderItem = orderItem;
    }

    // Getter for menuItem
    public MenuItem getMenuItem() {
        return menuItem;
    }

    // Setter for menuItem
    public void setMenuItem(MenuItem menuItem) {
        this.menuItem = menuItem;
    }

    // toString方法
    @Override
    public String toString() {
        return "OrderItemDetail{" +
                "orderItem=" + orderItem +
                ", menuItem=" + menuItem +
                '}';
    }

    // equals方法
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderItemDetail that = (OrderItemDetail) o;
        return Objects.equals(orderItem, that.orderItem) &&
                Objects.equals(menuItem, that.menuItem);
    }

    // hashCode方法
    @Override
    public int hashCode() {
        return Objects.hash(orderItem, menuItem);
    }
}