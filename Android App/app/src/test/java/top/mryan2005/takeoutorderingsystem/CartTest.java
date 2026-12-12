package top.mryan2005.takeoutorderingsystem;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.util.List;
import org.junit.Test;
import top.mryan2005.takeoutorderingsystem.util.Cart;
import top.mryan2005.takeoutorderingsystem.Mods.Order;
import top.mryan2005.takeoutorderingsystem.Mods.CartItem;
import top.mryan2005.takeoutorderingsystem.Mods.Combo;
import top.mryan2005.takeoutorderingsystem.Mods.MenuItem;
import top.mryan2005.takeoutorderingsystem.Mods.OrderRequestDto;
import static org.junit.Assert.*;

public class CartTest {
    private final Gson gson = new Gson();
    private final MenuItem tea = gson.fromJson("{\"id\":7,\"name\":\"Tea\",\"price\":4.5}", MenuItem.class);
    private final Combo meal = gson.fromJson("{\"id\":7,\"name\":\"Lunch\",\"price\":15}", Combo.class);

    @Test
    public void sameIdCanBelongToDifferentProducts() {
        assertNotEquals(tea.cartKey(), meal.cartKey());
        assertEquals("Tea", new CartItem(tea, 2).getName());
        assertEquals(9.0, new CartItem(tea, 2).getSubtotal(), 0.001);
    }

    @Test
    public void checkoutSendsOnlyTheProductKeysAndQuantities() {
        var order = OrderRequestDto.fromCart(List.of(new CartItem(tea, 2), new CartItem(meal, 1)));
        assertEquals(gson.fromJson("""
                {"items":[{"productId":7,"productType":"single","quantity":2},
                          {"productId":7,"productType":"combo","quantity":1}]}
                """, JsonObject.class), gson.toJsonTree(order));
    }

    @Test
    public void reorderUsesTheSamePayloadAsCheckoutEvenAfterAPriceChange() {
        Order old = gson.fromJson("""
                {"orderItems":[{"productId":7,"productType":"single","quantity":2,"purchasePrice":1.25}]}
                """, Order.class);
        assertEquals(gson.toJsonTree(OrderRequestDto.fromCart(List.of(new CartItem(tea, 2)))),
                gson.toJsonTree(OrderRequestDto.fromOrder(old)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void cannotReorderAnItemWithMissingType() {
        Order old = gson.fromJson("{\"orderItems\":[{\"productId\":7,\"quantity\":1}]}", Order.class);
        OrderRequestDto.fromOrder(old);
    }

    @Test
    public void oneCheckoutAtATimeAndOnlyPurchasedQuantitiesAreRemoved() {
        Cart cart = new Cart();
        assertFalse(cart.beginCheckout());
        cart.update(tea, 2);
        cart.update(meal, 1);
        assertTrue(cart.state().canCheckout());
        assertTrue(cart.beginCheckout());
        Cart.State pending = cart.state();
        assertFalse(pending.canCheckout());
        assertFalse(cart.beginCheckout());
        cart.update(tea, 3);
        cart.finishCheckout(true);
        assertEquals(24.0, pending.total(), 0.001);
        assertEquals(4.5, cart.state().total(), 0.001);
        assertEquals(1, cart.quantity(tea));
        assertEquals(0, cart.quantity(meal));
        assertTrue(cart.state().canCheckout());
    }

    @Test
    public void failedCheckoutAndLateSuccessDoNotDiscardNewSelections() {
        Cart cart = new Cart();
        cart.update(tea, 2);
        cart.beginCheckout();
        cart.finishCheckout(false);
        assertEquals(2, cart.quantity(tea));
        cart.beginCheckout();
        cart.clear();
        cart.update(tea, 1);
        cart.finishCheckout(true);
        assertEquals(1, cart.quantity(tea));
        cart.beginCheckout();
        cart.update(tea, 0);
        cart.update(tea, 3);
        cart.finishCheckout(true);
        assertEquals(3, cart.quantity(tea));
    }
}
