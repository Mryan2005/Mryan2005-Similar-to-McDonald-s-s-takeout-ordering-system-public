package top.takeoutorderingsystem.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.OrderItem;
import top.takeoutorderingsystem.backend.repository.OrderRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;
import top.takeoutorderingsystem.backend.pojo.dto.OrderItemDto;
import top.takeoutorderingsystem.backend.pojo.dto.OrderRequestDto;

@Service
public class OrderService {
    @Autowired
    OrderRepository orderRepo;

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
}