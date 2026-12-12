package top.takeoutorderingsystem.backend.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import top.takeoutorderingsystem.backend.pojo.*;
import top.takeoutorderingsystem.backend.pojo.dto.OrderItemDto;
import top.takeoutorderingsystem.backend.pojo.dto.OrderRequestDto;
import top.takeoutorderingsystem.backend.repository.OrderRepository;
import top.takeoutorderingsystem.backend.service.ProductCatalog.Key;
import top.takeoutorderingsystem.backend.service.ProductCatalog.Product;

@Service
@RequiredArgsConstructor
public class OrderService {
    private static final Set<String> PAYMENT_METHODS = Set.of("微信支付", "支付宝", "银行卡", "余额支付");
    private final OrderRepository orders;
    private final ProductCatalog catalog;

    public static final class InvalidOrder extends IllegalArgumentException {
        private InvalidOrder(String message) {
            super(message);
        }
    }

    private Key validatedKey(OrderItemDto item) {
        if (item == null || item.getProductId() == null || item.getQuantity() == null
                || item.getQuantity() < 1 || item.getQuantity() > 999) {
            throw new InvalidOrder("商品或数量无效");
        }
        return new Key(item.getProductType(), item.getProductId());
    }

    private OrderItem purchase(OrderItemDto item, Product product) {
        if (product == null || !product.available() || product.price() == null || product.price().signum() < 0) {
            throw new InvalidOrder("商品无效或已下架");
        }
        OrderItem line = new OrderItem();
        line.setProductId(item.getProductId());
        line.setProductType(item.getProductType());
        line.setProductName(product.name());
        line.setImageUrl(product.imageUrl());
        line.setQuantity(item.getQuantity());
        line.setPurchasePrice(product.price());
        line.setSubtotal(product.price().multiply(BigDecimal.valueOf(item.getQuantity())));
        return line;
    }

    @Transactional
    public Order createOrder(OrderRequestDto request, int customerId) {
        var items = request.getItems();
        if (items == null || items.isEmpty()) throw new InvalidOrder("订单不能为空");
        var products = catalog.load(items.stream().map(this::validatedKey).toList());
        var lines = items.stream()
                .map(item -> purchase(item, products.get(new Key(item.getProductType(), item.getProductId()))))
                .toList();
        return orders.save(Order.pending(customerId, lines));
    }

    private static ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "订单不存在");
    }

    private Order ownedOrder(int id, int customerId) {
        return orders.findByIdAndUserId(id, customerId).orElseThrow(OrderService::missing);
    }

    @Transactional(readOnly = true)
    public List<OrderItem> items(int id, int customerId) {
        return ownedOrder(id, customerId).getOrderItems();
    }

    public record Receipt(Order order, List<OrderItemDetail> items) {}

    @Transactional(readOnly = true)
    public Receipt receipt(int id, int customerId) {
        Order order = ownedOrder(id, customerId);
        var history = catalog.history(order.getOrderItems());
        var details = order.getOrderItems().stream().map(line -> {
            var product = history.display(line);
            MenuItem display = new MenuItem();
            display.setId(line.getProductId());
            display.setName(product.name());
            display.setPrice(line.getPurchasePrice());
            display.setImageUrl(product.imageUrl());
            return new OrderItemDetail(line, display);
        }).toList();
        return new Receipt(order, details);
    }

    @Transactional
    public void payOrder(int id, int customerId, String method) {
        Order order = orders.findLockedByIdAndUserId(id, customerId).orElseThrow(OrderService::missing);
        if (method != null && !PAYMENT_METHODS.contains(method)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "不支持该支付方式");
        }
        order.markPaid(method == null ? "模拟支付" : method);
    }
}
