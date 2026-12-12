package top.mryan2005.takeoutorderingsystem.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import top.mryan2005.takeoutorderingsystem.Mods.CartItem;
import top.mryan2005.takeoutorderingsystem.Mods.Product;

public final class Cart {
    public record State(List<CartItem> items, double total, boolean checkingOut) {
        public boolean canCheckout() { return !checkingOut && !items.isEmpty(); }
    }

    private final Map<String, CartItem> items = new LinkedHashMap<>();
    private final Map<String, Integer> submitted = new LinkedHashMap<>();
    private boolean checkingOut;

    public State state() {
        double total = 0;
        for (CartItem item : items.values()) total += item.getSubtotal();
        return new State(Collections.unmodifiableList(new ArrayList<>(items.values())), total, checkingOut);
    }

    public int quantity(Product product) {
        CartItem item = items.get(product.cartKey());
        return item == null ? 0 : item.getQuantity();
    }

    public void update(Product product, int quantity) {
        String key = product.cartKey();
        if (quantity > 0) items.put(key, new CartItem(product, quantity));
        else items.remove(key);
        // 结算期间先减少再加回的份数属于下一单。
        if (submitted.containsKey(key)) submitted.put(key, Math.max(0, Math.min(quantity, submitted.get(key))));
    }

    public boolean beginCheckout() {
        if (checkingOut || items.isEmpty()) return false;
        checkingOut = true;
        items.forEach((key, item) -> submitted.put(key, item.getQuantity()));
        return true;
    }

    public void finishCheckout(boolean purchased) {
        if (purchased) {
            submitted.forEach((key, count) -> items.computeIfPresent(key, (id, line) -> {
                int remaining = line.getQuantity() - count;
                return remaining > 0 ? new CartItem(line.getProduct(), remaining) : null;
            }));
        }
        submitted.clear();
        checkingOut = false;
    }

    public void clear() {
        items.clear();
        submitted.clear();
    }
}
