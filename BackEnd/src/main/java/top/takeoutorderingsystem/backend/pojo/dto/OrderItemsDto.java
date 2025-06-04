package top.takeoutorderingsystem.backend.pojo.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class OrderItemsDto implements Serializable {
    private Integer id;

    private Integer orderId;

    private Integer itemId;

    private BigDecimal purchasePrice;

    private Integer quantity;

    private BigDecimal subtotal;

    private Integer itemQuantity;

    private Integer productId;

}