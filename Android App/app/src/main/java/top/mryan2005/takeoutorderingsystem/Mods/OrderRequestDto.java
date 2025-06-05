package top.mryan2005.takeoutorderingsystem.Mods; // 或dto包
import java.util.List;
public class OrderRequestDto {
    private Integer userId;
    private Double totalPrice; // 注意类型匹配，后端是BigDecimal，前端用Double，Gson会处理
    private List<OrderItemDto> items;

    // Constructor, Getters, Setters
    public OrderRequestDto(Integer userId, Double totalPrice, List<OrderItemDto> items) {
        this.userId = userId;
        this.totalPrice = totalPrice;
        this.items = items;
    }
}