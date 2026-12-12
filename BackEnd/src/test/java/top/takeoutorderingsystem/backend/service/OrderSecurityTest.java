package top.takeoutorderingsystem.backend.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import top.takeoutorderingsystem.backend.pojo.OrderItem;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import top.takeoutorderingsystem.backend.pojo.MenuItem;
import top.takeoutorderingsystem.backend.pojo.Combo;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.dto.OrderItemDto;
import top.takeoutorderingsystem.backend.pojo.dto.OrderRequestDto;
import top.takeoutorderingsystem.backend.repository.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderSecurityTest {
    private final MenuItemRepository menu = mock(MenuItemRepository.class);
    private final ComboRepository combos = mock(ComboRepository.class);
    private final OrderRepository orders = mock(OrderRepository.class);
    private final ProductCatalog catalog = new ProductCatalog(menu, combos);
    private final OrderService service = new OrderService(orders, catalog);

    @Test
    void usesAuthenticatedCustomerAndCatalogPrices() {
        when(orders.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));
        var product = new MenuItem();
        product.setPrice(BigDecimal.TEN);
        product.setIsAvailable(true);
        product.setId(1);
        when(menu.findAllById(Set.of(1))).thenReturn(List.of(product));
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
        Order order = new Order();
        order.setOrderItems(List.of());
        when(orders.findByIdAndUserId(1, 2)).thenReturn(Optional.of(order));
        assertTrue(service.items(1, 2).isEmpty());
        assertThrows(ResponseStatusException.class, () -> service.items(1, 3));
        assertThrows(ResponseStatusException.class, () -> service.receipt(1, 3));
    }

    @Test
    void batchLookupSeparatesMatchingIdsAndSkipsSnapshots() {
        var line = new OrderItem();
        line.setProductName("Historical");
        assertEquals("Historical", catalog.history(List.of(line)).display(line).name());
        verifyNoInteractions(menu, combos);

        var single = new MenuItem();
        single.setId(1);
        single.setName("Single");
        var meal = new Combo();
        meal.setId(1);
        meal.setName("Meal");
        when(menu.findAllById(Set.of(1))).thenReturn(List.of(single));
        when(combos.findAllById(Set.of(1))).thenReturn(List.of(meal));
        var key = new ProductCatalog.Key("single", 1);
        var mealKey = new ProductCatalog.Key("combo", 1);
        var products = catalog.load(List.of(key, mealKey, key, mealKey));
        assertEquals("Single", products.get(key).name());
        assertEquals("Meal", products.get(mealKey).name());
        verify(menu).findAllById(Set.of(1));
        verify(combos).findAllById(Set.of(1));
    }
}
