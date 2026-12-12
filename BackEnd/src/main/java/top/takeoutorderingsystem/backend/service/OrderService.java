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
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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

    private BigDecimal unitPrice(OrderItemDto item) {
        if (item == null || item.getProductId() == null || item.getProductType() == null
                || item.getQuantity() == null || item.getQuantity() < 1 || item.getQuantity() > 999) {
            throw new IllegalArgumentException();
        }
        BigDecimal price = switch (item.getProductType()) {
            case "single" -> menuItemRepository.findById(item.getProductId())
                    .filter(m -> Boolean.TRUE.equals(m.getIsAvailable())).map(MenuItem::getPrice).orElse(null);
            case "combo" -> combos.findById(item.getProductId())
                    .filter(c -> Boolean.TRUE.equals(c.getIsAvailable())).map(c -> c.getPrice()).orElse(null);
            default -> null;
        };
        if (price == null || price.signum() < 0) throw new IllegalArgumentException();
        return price;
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
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order); // 关键：关联到父订单
            orderItem.setProductId(itemDto.getProductId());
            orderItem.setProductType(itemDto.getProductType());
            orderItem.setQuantity(itemDto.getQuantity());
            BigDecimal price = unitPrice(itemDto);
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

    // 根据订单号获取订单商品及商品详情
    public List<OrderItemDetail> getOrderDetails(Integer orderId) {
        List<OrderItem> orderItems = getOrderItemsByOrderId(orderId);

        return orderItems.stream().map(orderItem -> {
            OrderItemDetail detail = new OrderItemDetail();
            detail.setOrderItem(orderItem);

            menuItemRepository.findById(orderItem.getMenuItemId())
                    .ifPresent(detail::setMenuItem);

            return detail;
        }).collect(Collectors.toList());
    }

    public boolean payOrder(int orderId, int uid) {
        Optional<Order> orderOpt = orderRepo.findById(orderId);
        if (orderOpt.isEmpty()) {
            return false; // 订单不存在
        }

        Order order = orderOpt.get();
        if (order.getIsPaid() || !order.getUserId().equals(uid)) {
            return false; // 订单已支付或用户ID不匹配
        }

        // 模拟支付逻辑（实际应用中应集成支付网关）
        order.setIsPaid(true);
        order.setUpdatedAt(LocalDateTime.now());

        orderRepo.save(order);
        return true;
    }
}