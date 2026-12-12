package top.mryan2005.takeoutorderingsystem.util;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.Collections;
import java.util.List;
import top.mryan2005.takeoutorderingsystem.Mods.CartItem;
import top.mryan2005.takeoutorderingsystem.Mods.Product;

public final class CartManager {
    private static final CartManager INSTANCE = new CartManager();
    private final Cart cart = new Cart();
    private final MutableLiveData<Cart.State> state = new MutableLiveData<>(cart.state());

    private CartManager() {}

    public static CartManager getInstance() { return INSTANCE; }
    public LiveData<Cart.State> state() { return state; }
    public int getQuantity(Product product) { return cart.quantity(product); }

    public void updateItemQuantity(Product product, int quantity) {
        cart.update(product, quantity);
        state.setValue(cart.state());
    }

    public List<CartItem> beginCheckout() {
        if (!cart.beginCheckout()) return Collections.emptyList();
        Cart.State pending = cart.state();
        state.setValue(pending);
        return pending.items();
    }

    public void finishCheckout(boolean purchased) {
        cart.finishCheckout(purchased);
        state.setValue(cart.state());
    }

    public void clearCart() {
        cart.clear();
        state.setValue(cart.state());
    }
}
