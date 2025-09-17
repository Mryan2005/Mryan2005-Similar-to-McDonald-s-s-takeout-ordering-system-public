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

    @Transactional(readOnly = true)
    public Object getInfo(Integer orderId) {
        Long orderIdLong = orderId.longValue();

        // 3. 查询订单项（直接返回List）
        Optional<OrderItem> items = orderRepo.findByOrderId(orderIdLong);

        // 5. 返回结果（确保不为null）
        return items != null ? items : Collections.emptyList();
    }

    @Transactional // 确保订单和订单项的保存是原子操作
    public Order createOrder(OrderRequestDto orderRequestDto) {
        Order order = new Order();
        order.setUserId(orderRequestDto.getUserId()); // 实际应用中应从认证信息获取
        order.setTotalPrice(orderRequestDto.getTotalPrice());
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
            orderItem.setPurchasePrice(itemDto.getPurchasePrice());
            orderItem.setSubtotal(itemDto.getSubtotal());
            orderItems.add(orderItem);
        }
        order.setOrderItems(orderItems);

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