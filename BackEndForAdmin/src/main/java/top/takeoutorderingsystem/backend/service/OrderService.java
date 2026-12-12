package top.takeoutorderingsystem.backend.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import top.takeoutorderingsystem.backend.exception.OrderConflict;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.OrderAndItsItem;
import top.takeoutorderingsystem.backend.pojo.dto.OrderDTO;
import top.takeoutorderingsystem.backend.repository.OrderRepository;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orders;
    private final ProductCatalog catalog;

    public Optional<OrderDTO> getOrderById(int id) {
        return orders.findById(id).map(OrderDTO::from);
    }

    public List<OrderDTO> getOrdersByUserId(int userId) {
        return orders.findByUserId(userId).stream().map(OrderDTO::from).toList();
    }

    public List<OrderDTO> getTop5Orders() {
        return orders.findTop5ByOrderByCreatedAtDescIdDesc().stream().map(OrderDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderAndItsItem> getAllOrderAndItsItems() {
        var result = orders.findAllWithOrderItems();
        var history = catalog.history(result.stream().flatMap(order -> order.getOrderItems().stream()).toList());
        return result.stream().map(order -> OrderAndItsItem.from(order, history)).toList();
    }

    private Order lock(Integer id) {
        if (id == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "缺少订单编号");
        return orders.findLockedById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "订单不存在"));
    }

    @Transactional
    public Order updateOrderStatus(Integer id, String status) {
        Order order = lock(id);
        order.transitionTo(status);
        return order;
    }

    @Transactional
    public OrderDTO updatePaymentStatus(int id, boolean paid) {
        Order order = lock(id);
        if (!paid) throw new OrderConflict("不能撤销付款");
        order.markPaid("商家确认");
        return OrderDTO.from(order);
    }

    @Transactional
    public boolean deleteOrder(int id) {
        return orders.findLockedById(id).map(order -> {
            orders.delete(order);
            return true;
        }).orElse(false);
    }

    public long completedCount() {
        return orders.countByStatus("completed");
    }

    public BigDecimal salesOn(LocalDate day) {
        return orders.salesBetween(day.atStartOfDay(), day.plusDays(1).atStartOfDay()).orElse(BigDecimal.ZERO);
    }
}
