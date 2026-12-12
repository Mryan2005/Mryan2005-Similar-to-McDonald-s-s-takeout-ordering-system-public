package top.mryan2005.takeoutorderingsystem.Mods;

import java.util.ArrayList;
import java.util.List;

// 身份来自登录令牌，成交价和总额由服务端计算。
public final class OrderRequestDto {
    private final List<Line> items = new ArrayList<>();

    private OrderRequestDto() {}

    public static OrderRequestDto fromCart(List<CartItem> cart) {
        OrderRequestDto request = new OrderRequestDto();
        for (CartItem item : cart) {
            Product product = item.getProduct();
            request.items.add(new Line(product.getId(), product.getProductType(), item.getQuantity()));
        }
        return request;
    }

    public static OrderRequestDto fromOrder(Order order) {
        OrderRequestDto request = new OrderRequestDto();
        for (OrderItem item : order.getOrderItems()) {
            request.items.add(new Line(Integer.parseInt(item.getItemId()), item.getProductType(), item.getQuantity()));
        }
        if (request.items.isEmpty()) throw new IllegalArgumentException("订单没有商品");
        return request;
    }

    private static final class Line {
        private final Integer productId;
        private final String productType;
        private final int quantity;

        private Line(int id, String type, int quantity) {
            if (id <= 0 || quantity <= 0 || !("single".equals(type) || "combo".equals(type))) {
                throw new IllegalArgumentException("商品信息不完整");
            }
            this.productId = id;
            this.productType = type;
            this.quantity = quantity;
        }
    }
}
