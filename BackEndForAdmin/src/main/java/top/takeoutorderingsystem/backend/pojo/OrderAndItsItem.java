package top.takeoutorderingsystem.backend.pojo;

import lombok.Data;

import java.util.List;

@Data
public class OrderAndItsItem {
    private Order order;
    private List<Line> items;

    public record Line(Integer id, Integer productId, String productType, String name, String imageUrl,
                       Integer quantity, java.math.BigDecimal price, java.math.BigDecimal subtotal) {}
}
