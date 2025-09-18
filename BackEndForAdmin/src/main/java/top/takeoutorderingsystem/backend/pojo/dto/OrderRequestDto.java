package top.takeoutorderingsystem.backend.pojo.dto; // 新建dto包

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderRequestDto {
    private Integer userId; // 需要从前端获取当前登录用户ID
    private BigDecimal totalPrice;
    private List<OrderItemDto> items;
}