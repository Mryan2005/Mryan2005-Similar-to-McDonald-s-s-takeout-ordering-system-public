package top.takeoutorderingsystem.backend.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import top.takeoutorderingsystem.backend.pojo.MenuItem;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.dto.OrderItemDto;
import top.takeoutorderingsystem.backend.pojo.dto.OrderRequestDto;
import top.takeoutorderingsystem.backend.repository.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderSecurityTest {
    private final MenuItemRepository menu = mock(MenuItemRepository.class);
    private final OrderService service = new OrderService(mock(OrderItemRepository.class), menu);

    @Test
    void usesAuthenticatedCustomerAndCatalogPrices() {
        service.orderRepo = mock(OrderRepository.class);
        when(service.orderRepo.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));
        var product = new MenuItem();
        product.setPrice(BigDecimal.TEN);
        product.setIsAvailable(true);
        when(menu.findById(1)).thenReturn(Optional.of(product));
        var item = new OrderItemDto();
        item.setProductId(1);
        item.setProductType("single");
        item.setQuantity(2);
        item.setPurchasePrice(BigDecimal.ZERO);
        var request = new OrderRequestDto();
        request.setUserId(2);
        request.setTotalPrice(BigDecimal.ZERO);
        request.setItems(List.of(item));
        var order = service.createOrder(request, 1);
        assertEquals(1, order.getUserId());
        assertEquals(BigDecimal.valueOf(20), order.getTotalPrice());
        assertEquals(order.getTotalPrice(), order.getOrderItems().getFirst().getSubtotal());
        product.setIsAvailable(false);
        assertThrows(IllegalArgumentException.class, () -> service.createOrder(request, 1));
        item.setQuantity(-1);
        assertThrows(IllegalArgumentException.class, () -> service.createOrder(request, 1));
    }

    @Test
    void onlyOwnerCanReadOrder() {
        service.orderRepo = mock(OrderRepository.class);
        when(service.orderRepo.existsByIdAndUserId(1, 2)).thenReturn(true);
        service.requireOwner(1, 2);
        assertThrows(ResponseStatusException.class, () -> service.requireOwner(1, 3));
    }
}
