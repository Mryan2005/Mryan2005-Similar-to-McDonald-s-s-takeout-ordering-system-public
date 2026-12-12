package top.takeoutorderingsystem.backend.service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import top.takeoutorderingsystem.backend.pojo.OrderItem;
import top.takeoutorderingsystem.backend.repository.ComboRepository;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.OrderAndItsItem;
import top.takeoutorderingsystem.backend.repository.MenuItemRepository;
import top.takeoutorderingsystem.backend.repository.OrderRepository;
import top.takeoutorderingsystem.backend.pojo.dto.OrderDTO;



import java.time.LocalDateTime;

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

    private static final Map<String, String> NEXT = Map.of(
            "pending", "confirmed", "confirmed", "preparing",
            "preparing", "delivering", "delivering", "completed");

    private void transition(Order order, String next) {
        if (order.getStatus() == null || !NEXT.containsKey(order.getStatus()) || (!"cancelled".equals(next)
                && (!Boolean.TRUE.equals(order.getIsPaid()) || !NEXT.get(order.getStatus()).equals(next)))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "订单状态已变化或尚未支付，请刷新");
        }
        order.setStatus(next);
        order.setUpdatedAt(LocalDateTime.now());
    }

    @Transactional
    public Optional<OrderDTO> updateOrderStatus(Integer id, String status) {
        return orderRepository.findLockedById(id).map(order -> {
            transition(order, status);
            return convertToDTO(order);
        });
    }

    @Transactional
    public Optional<OrderDTO> updatePaymentStatus(Integer id, Boolean isPaid) {
        return orderRepository.findLockedById(id).map(order -> {
            if (!"pending".equals(order.getStatus()) || !Boolean.TRUE.equals(isPaid)
                    || Boolean.TRUE.equals(order.getIsPaid())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "订单已支付或已关闭");
            }
            order.setIsPaid(true);
            order.setPaymentMethod("商家确认");
            order.setUpdatedAt(LocalDateTime.now());
            return convertToDTO(order);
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

    @Transactional
    public Order updateOrder(Order request) {
        if (request.getId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Order order = orderRepository.findLockedById(request.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        transition(order, request.getStatus());
        return order;
    }

    public Long countFinshedOrders() {
        return orderRepository.countByStatus("completed");
    }

    public Double countTodayFinshedOrders() {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        return orderRepository.findByStatus("completed").stream()
                .filter(order -> Boolean.TRUE.equals(order.getIsPaid()) && order.getTotalPrice() != null && order.getUpdatedAt() != null
                        && !order.getUpdatedAt().isBefore(startOfDay) && order.getUpdatedAt().isBefore(startOfDay.plusDays(1)))
                .mapToDouble(order -> order.getTotalPrice().doubleValue())
                .sum();
    }

    // 根据订单号获取订单商品及商品详情
    @Autowired private ComboRepository combos;

    private OrderAndItsItem.Line line(OrderItem line) {
        String name = line.getProductName();
        String image = line.getImageUrl();
        if (name == null && line.getProductId() != null) {
            if ("combo".equals(line.getProductType())) {
                var item = combos.findById(line.getProductId()).orElse(null);
                if (item != null) {
                    name = item.getName();
                    image = item.getImageUrl();
                }
            } else {
                var item = menuItemRepository.findById(line.getProductId()).orElse(null);
                if (item != null) {
                    name = item.getName();
                    image = item.getImageUrl();
                }
            }
        }
        return new OrderAndItsItem.Line(line.getId(), line.getProductId(), line.getProductType(),
                name == null ? "已下架商品" : name, image, line.getQuantity(), line.getPurchasePrice(), line.getSubtotal());
    }

    @Transactional(readOnly = true)
    public List<OrderAndItsItem> getAllOrderAndItsItems() {
        return orderRepository.findAllWithOrderItems().stream().map(order -> {
            var response = new OrderAndItsItem();
            response.setOrder(order);
            response.setItems(order.getOrderItems().stream().map(this::line).toList());
            return response;
        }).toList();
    }
}
