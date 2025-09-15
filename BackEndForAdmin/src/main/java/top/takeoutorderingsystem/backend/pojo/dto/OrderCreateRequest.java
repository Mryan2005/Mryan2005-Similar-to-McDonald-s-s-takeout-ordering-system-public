package top.takeoutorderingsystem.backend.pojo.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderCreateRequest {
    @NotNull
    private Integer userId;

    @NotEmpty
    private List<String> items;

    @NotNull
    private BigDecimal totalPrice;

    private String paymentMethod;
}
