package top.mryan2005.takeoutorderingsystem.util;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.ArrayList;
import java.util.LinkedHashMap; // 保持插入顺序
import java.util.List;
import java.util.Map;
import top.mryan2005.takeoutorderingsystem.Mods.CartItem;
import top.mryan2005.takeoutorderingsystem.Mods.Combo;
import top.mryan2005.takeoutorderingsystem.Mods.MenuItem;


public class CartManager {
    private static CartManager instance;
    // 使用Map存储，key为商品ID_类型 (例如 "1_single", "2_combo")，value为CartItem
    private final Map<String, CartItem> cartItemsMap = new LinkedHashMap<>();
    private final MutableLiveData<List<CartItem>> cartItemsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Double> totalAmountLiveData = new MutableLiveData<>(0.0);

    private CartManager() {
        updateLiveData();
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    private String generateKey(Object product, String productType) {
        Integer id = null;
        if (product instanceof MenuItem) id = ((MenuItem) product).getId();
        else if (product instanceof Combo) id = ((Combo) product).getId();
        if (id == null) throw new IllegalArgumentException("Product ID cannot be null");
        return id + "_" + productType;
    }

    public void addItem(Object product, String productType) {
        String key = generateKey(product, productType);
        CartItem currentItem = cartItemsMap.get(key);
        if (currentItem != null) {
            currentItem.setQuantity(currentItem.getQuantity() + 1);
        } else {
            cartItemsMap.put(key, new CartItem(product, 1, productType));
        }
        updateLiveData();
    }

    public void removeItem(Object product, String productType) {
        String key = generateKey(product, productType);
        CartItem currentItem = cartItemsMap.get(key);
        if (currentItem != null) {
            int newQuantity = currentItem.getQuantity() - 1;
            if (newQuantity <= 0) {
                cartItemsMap.remove(key);
            } else {
                currentItem.setQuantity(newQuantity);
            }
            updateLiveData();
        }
    }

    public void updateItemQuantity(Object product, String productType, int quantity) {
        String key = generateKey(product, productType);
        if (quantity <= 0) {
            cartItemsMap.remove(key);
        } else {
            CartItem currentItem = cartItemsMap.get(key);
            if (currentItem != null) {
                currentItem.setQuantity(quantity);
            } else { // 如果不存在，则添加（通常用于详情页直接设置数量）
                cartItemsMap.put(key, new CartItem(product, quantity, productType));
            }
        }
        updateLiveData();
    }


    public int getQuantity(Object product, String productType) {
        String key = generateKey(product, productType);
        CartItem currentItem = cartItemsMap.get(key);
        return (currentItem != null) ? currentItem.getQuantity() : 0;
    }

    public LiveData<List<CartItem>> getCartItemsLiveData() {
        return cartItemsLiveData;
    }

    public List<CartItem> getCartItems() { // 直接获取当前列表
        return new ArrayList<>(cartItemsMap.values());
    }

    public LiveData<Double> getTotalAmountLiveData() {
        return totalAmountLiveData;
    }

    private void updateLiveData() {
        cartItemsLiveData.postValue(new ArrayList<>(cartItemsMap.values()));
        calculateTotalAmount();
    }

    private void calculateTotalAmount() {
        double total = 0;
        for (CartItem item : cartItemsMap.values()) {
            total += item.getSubtotal();
        }
        totalAmountLiveData.postValue(total);
    }

    public void clearCart() {
        cartItemsMap.clear();
        updateLiveData();
    }
}