package top.takeoutorderingsystem.backend.pojo.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemDto {
    private Integer productId;
    private String productType; // "single" or "combo"
    private Integer quantity;
    private BigDecimal purchasePrice;
    private BigDecimal subtotal;
}
