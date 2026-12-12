package top.takeoutorderingsystem.backend.pojo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import top.takeoutorderingsystem.backend.pojo.Order;

public record OrderDTO(Integer id, Integer userId, BigDecimal totalPrice, String status,
                       LocalDateTime createdAt, LocalDateTime updatedAt, Boolean isPaid, String paymentMethod) {
    public static OrderDTO from(Order order) {
        return new OrderDTO(order.getId(), order.getUserId(), order.getTotalPrice(), order.getStatus(),
                order.getCreatedAt(), order.getUpdatedAt(), order.getIsPaid(), order.getPaymentMethod());
    }
}
