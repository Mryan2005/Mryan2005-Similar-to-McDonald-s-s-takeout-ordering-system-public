package top.takeoutorderingsystem.backend.pojo.dto; // 新建dto包

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderRequestDto {
    private Integer userId; // 兼容旧客户端，服务端使用已认证的用户 ID
    private BigDecimal totalPrice;
    private List<OrderItemDto> items;
}