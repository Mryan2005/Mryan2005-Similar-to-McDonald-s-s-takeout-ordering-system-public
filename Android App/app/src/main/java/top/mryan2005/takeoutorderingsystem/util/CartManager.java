package top.mryan2005.takeoutorderingsystem.util;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import top.mryan2005.takeoutorderingsystem.Mods.CartItem;
import top.mryan2005.takeoutorderingsystem.Mods.Product;

public final class CartManager {
    private static final CartManager INSTANCE = new CartManager();
    private final Map<String, CartItem> items = new LinkedHashMap<>();
    private final MutableLiveData<List<CartItem>> contents = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Double> total = new MutableLiveData<>(0.0);
    private final MutableLiveData<Boolean> checkingOut = new MutableLiveData<>(false);

    private CartManager() {}

    public static CartManager getInstance() { return INSTANCE; }
    public LiveData<List<CartItem>> getCartItemsLiveData() { return contents; }
    public LiveData<Double> getTotalAmountLiveData() { return total; }
    public LiveData<Boolean> checkingOut() { return checkingOut; }
    public List<CartItem> getCartItems() { return new ArrayList<>(items.values()); }

    public int getQuantity(Product product) {
        CartItem item = items.get(product.cartKey());
        return item == null ? 0 : item.getQuantity();
    }

    public void updateItemQuantity(Product product, int quantity) {
        if (quantity <= 0) items.remove(product.cartKey());
        else items.put(product.cartKey(), new CartItem(product, quantity));
        publish();
    }

    // 切换页面时仍保留下单状态，避免重复提交。
    public List<CartItem> beginCheckout() {
        if (Boolean.TRUE.equals(checkingOut.getValue()) || items.isEmpty()) return List.of();
        checkingOut.setValue(true);
        return getCartItems();
    }

    public void finishCheckout(List<CartItem> submitted, boolean purchased) {
        if (purchased) {
            for (CartItem line : submitted) {
                // 结算时顾客可能已修改购物车，只扣除原来提交的数量。
                Product product = line.getProduct();
                CartItem current = items.get(product.cartKey());
                if (current == null) continue;
                int remaining = current.getQuantity() - line.getQuantity();
                if (remaining <= 0) items.remove(product.cartKey());
                else items.put(product.cartKey(), new CartItem(current.getProduct(), remaining));
            }
            publish();
        }
        checkingOut.setValue(false);
    }

    public void clearCart() {
        items.clear();
        publish();
    }

    private void publish() {
        contents.setValue(getCartItems());
        double amount = 0;
        for (CartItem item : items.values()) amount += item.getSubtotal();
        total.setValue(amount);
    }
}
