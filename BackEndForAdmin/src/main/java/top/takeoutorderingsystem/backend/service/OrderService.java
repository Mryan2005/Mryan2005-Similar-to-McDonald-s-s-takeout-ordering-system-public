package top.takeoutorderingsystem.backend.service;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.pojo.MenuItem;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.OrderAndItsItem;
import top.takeoutorderingsystem.backend.repository.MenuItemRepository;
import top.takeoutorderingsystem.backend.repository.OrderRepository;
import top.takeoutorderingsystem.backend.pojo.dto.OrderDTO;
import top.takeoutorderingsystem.backend.pojo.dto.OrderCreateRequest;

import java.nio.channels.FileChannel;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<OrderDTO> getOrderById(Integer id) {
        return orderRepository.findById(id)
                .map(this::convertToDTO);
    }

    public List<OrderDTO> getOrdersByUserId(Integer userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<OrderDTO> updateOrderStatus(Integer id, String status) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setStatus(status);
                    order.setUpdatedAt(LocalDateTime.now());
                    return convertToDTO(orderRepository.save(order));
                });
    }

    public Optional<OrderDTO> updatePaymentStatus(Integer id, Boolean isPaid) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setIsPaid(isPaid);
                    order.setUpdatedAt(LocalDateTime.now());
                    return convertToDTO(orderRepository.save(order));
                });
    }

    public boolean deleteOrder(Integer id) {
        if (orderRepository.existsById(id)) {
            orderRepository.deleteById(id);
            return true;
        }
        return false;
    }

    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setUserId(order.getUserId());
        dto.setTotalPrice(order.getTotalPrice());
        dto.setStatus(order.getStatus());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        dto.setIsPaid(order.getIsPaid());
        dto.setPaymentMethod(order.getPaymentMethod());
        return dto;
    }

    public List<OrderDTO> getTop5Orders() {
        return orderRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Order updateOrder(Order order) {
        order.setUpdatedAt(LocalDateTime.now());
        return orderRepository.save(order);
    }

    public Long countFinshedOrders() {
        return orderRepository.countByStatus("completed");
    }

    public Double countTodayFinshedOrders() {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        return orderRepository.findByStatus("completed").stream()
                .filter(order -> order.getUpdatedAt().isAfter(startOfDay))
                .mapToDouble(order -> order.getTotalPrice().doubleValue())
                .sum();
    }

    // 根据订单号获取订单商品及商品详情
    public List<OrderAndItsItem> getAllOrderAndItsItems() {
        List<Order> orders = orderRepository.findAll();

        return orders.stream() // 改为普通流
                .map(order -> {
                    OrderAndItsItem orderAndItsItem = new OrderAndItsItem();

                    // 直接使用 @OneToMany 关系获取订单项
                    List<MenuItem> menuItems = order.getOrderItems().stream()
                            .map(orderItem -> menuItemRepository.findById(orderItem.getMenuItemId()))
                            .filter(Optional::isPresent)
                            .map(Optional::get)
                            .collect(Collectors.toList());

                    orderAndItsItem.setOrder(order);
                    orderAndItsItem.setItems(menuItems);
                    return orderAndItsItem;
                })
                .collect(Collectors.toList());
    }


}
