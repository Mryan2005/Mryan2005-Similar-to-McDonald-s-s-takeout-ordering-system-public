package top.takeoutorderingsystem.backend.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class OrdersDto implements Serializable {

    @NotNull
    private Integer orderId;

    @NotNull
    private Integer uid;

    @NotNull
    private Date orderDate;

    @NotNull
    private BigDecimal totalAmount;

    @NotNull
    private String status;

}