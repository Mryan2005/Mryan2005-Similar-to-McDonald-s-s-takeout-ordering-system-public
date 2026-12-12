package top.takeoutorderingsystem.backend.pojo;

import java.math.BigDecimal;
import java.util.List;
import top.takeoutorderingsystem.backend.service.ProductCatalog.History;

public record OrderAndItsItem(Order order, List<Line> items) {
    public record Line(Integer id, Integer productId, String productType, String name, String imageUrl,
                       Integer quantity, BigDecimal price, BigDecimal subtotal) {}

    public static OrderAndItsItem from(Order order, History history) {
        var items = order.getOrderItems().stream().map(line -> {
            var product = history.display(line);
            return new Line(line.getId(), line.getProductId(), line.getProductType(), product.name(),
                    product.imageUrl(), line.getQuantity(), line.getPurchasePrice(), line.getSubtotal());
        }).toList();
        return new OrderAndItsItem(order, items);
    }
}
