package top.takeoutorderingsystem.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.pojo.MenuItem;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.OrderItem;
import top.takeoutorderingsystem.backend.pojo.OrderItemDetail;
import top.takeoutorderingsystem.backend.repository.MenuItemRepository;
import top.takeoutorderingsystem.backend.repository.OrderItemRepository;
import top.takeoutorderingsystem.backend.repository.OrderRepository;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import top.takeoutorderingsystem.backend.repository.ComboRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.Set;
import java.util.List;
import java.util.Optional;


import org.springframework.transaction.annotation.Transactional;
import top.takeoutorderingsystem.backend.pojo.dto.OrderItemDto;
import top.takeoutorderingsystem.backend.pojo.dto.OrderRequestDto;

@Service
public class OrderService {
    private final OrderItemRepository orderItemRepository;
    private final MenuItemRepository menuItemRepository;

    @Autowired
    OrderRepository orderRepo;

    @Autowired
    public OrderService(OrderItemRepository orderItemRepository,
                        MenuItemRepository menuItemRepository) {
        this.orderItemRepository = orderItemRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Autowired
    ComboRepository combos;

    public void requireOwner(Integer orderId, int customerId) {
        if (!orderRepo.existsByIdAndUserId(orderId, customerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    private record Product(String name, String image, BigDecimal price) {}

    private Product product(Integer id, String type, boolean forSale) {
        if (id == null || type == null) return null;
        return switch (type) {
            case "single" -> menuItemRepository.findById(id)
                    .filter(m -> !forSale || Boolean.TRUE.equals(m.getIsAvailable()))
                    .map(m -> new Product(m.getName(), m.getImageUrl(), m.getPrice())).orElse(null);
            case "combo" -> combos.findById(id)
                    .filter(c -> !forSale || Boolean.TRUE.equals(c.getIsAvailable()))
                    .map(c -> new Product(c.getName(), c.getImageUrl(), c.getPrice())).orElse(null);
            default -> null;
        };
    }

    private Product forSale(OrderItemDto item) {
        if (item == null || item.getQuantity() == null || item.getQuantity() < 1 || item.getQuantity() > 999) {
            throw new IllegalArgumentException();
        }
        Product product = product(item.getProductId(), item.getProductType(), true);
        if (product == null || product.price() == null || product.price().signum() < 0) {
            throw new IllegalArgumentException();
        }
        return product;
    }

    @Transactional // 确保订单和订单项的保存是原子操作
    public Order createOrder(OrderRequestDto orderRequestDto, int customerId) {
        Order order = new Order();
        order.setUserId(customerId);
        BigDecimal total = BigDecimal.ZERO;
        order.setCreatedAt(LocalDateTime.now());
        order.setIsPaid(false); // 未支付
        order.setPaymentMethod(null); // 支付方式为空
        order.setStatus("pending"); // 初始状态为待处理
        // order.setUpdatedAt(null); // JPA会自动处理或按需设置

        List<OrderItem> orderItems = new ArrayList<>();
        for (OrderItemDto itemDto : orderRequestDto.getItems()) {
            Product product = forSale(itemDto);
            OrderItem orderItem = new OrderItem();
            orderItem.setProductName(product.name());
            orderItem.setImageUrl(product.image());
            orderItem.setOrder(order); // 关键：关联到父订单
            orderItem.setProductId(itemDto.getProductId());
            orderItem.setProductType(itemDto.getProductType());
            orderItem.setQuantity(itemDto.getQuantity());
            BigDecimal price = product.price();
            BigDecimal subtotal = price.multiply(BigDecimal.valueOf(itemDto.getQuantity()));
            total = total.add(subtotal);
            orderItem.setPurchasePrice(price);
            orderItem.setSubtotal(subtotal);
            orderItems.add(orderItem);
        }
        order.setOrderItems(orderItems);
        order.setTotalPrice(total);

        return orderRepo.save(order);
    }
    // 根据订单号获取订单商品列表
    public List<OrderItem> getOrderItemsByOrderId(Integer orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }

    // 根据商品编号获取商品详情
    public Optional<MenuItem> getMenuItemById(Integer itemId) {
        return menuItemRepository.findById(itemId);
    }

    private OrderItemDetail detail(OrderItem line) {
        // 旧订单未保存快照，按商品类型和编号回查，避免同编号的套餐和单品串单。
        Product item = line.getProductName() == null
                ? product(line.getProductId(), line.getProductType(), false)
                : new Product(line.getProductName(), line.getImageUrl(), line.getPurchasePrice());
        MenuItem display = new MenuItem();
        display.setId(line.getProductId());
        display.setName(item == null ? "已下架商品" : item.name());
        display.setPrice(line.getPurchasePrice());
        display.setImageUrl(item == null ? null : item.image());
        return new OrderItemDetail(line, display);
    }

    public List<OrderItemDetail> getOrderDetails(Integer orderId) {
        return getOrderItemsByOrderId(orderId).stream().map(this::detail).toList();
    }

    public record Receipt(Order order, List<OrderItemDetail> items) {}

    @Transactional(readOnly = true)
    public Receipt receipt(int id, int customerId) {
        Order order = orderRepo.findById(id).filter(o -> o.getUserId().equals(customerId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "订单不存在"));
        return new Receipt(order, order.getOrderItems().stream().map(this::detail).toList());
    }

    // 仅用于示例支付，不发起实际扣款。
    @Transactional
    public void payOrder(int id, int customerId, String method) {
        Order order = orderRepo.findLockedById(id).filter(o -> o.getUserId().equals(customerId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "订单不存在"));
        if (!"pending".equals(order.getStatus()) || Boolean.TRUE.equals(order.getIsPaid())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "订单已支付或已关闭");
        }
        if (method != null && !Set.of("微信支付", "支付宝", "银行卡", "余额支付").contains(method)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "不支持该支付方式");
        }
        order.setIsPaid(true);
        order.setPaymentMethod(method == null ? "模拟支付" : method);
        order.setUpdatedAt(LocalDateTime.now());
    }
}
