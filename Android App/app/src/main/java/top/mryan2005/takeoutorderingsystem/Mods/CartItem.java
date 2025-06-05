package top.mryan2005.takeoutorderingsystem.Mods;

public class CartItem {
    private Object product; // 可以是 MenuItem 或 Combo
    private int quantity;
    private String productType; // "single" 或 "combo" 用于区分

    public CartItem(Object product, int quantity, String productType) {
        this.product = product;
        this.quantity = quantity;
        this.productType = productType;
    }

    public Object getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getProductType() { return productType; }

    // 便捷方法获取通用属性
    public Integer getId() {
        if (product instanceof MenuItem) return ((MenuItem) product).getId();
        if (product instanceof Combo) return ((Combo) product).getId();
        return null;
    }

    public String getName() {
        if (product instanceof MenuItem) return ((MenuItem) product).getName();
        if (product instanceof Combo) return ((Combo) product).getName();
        return "Unknown";
    }

    public Double getPrice() {
        if (product instanceof MenuItem) return ((MenuItem) product).getPrice();
        if (product instanceof Combo) return ((Combo) product).getPrice();
        return 0.0;
    }

    public String getImageUrl() {
        if (product instanceof MenuItem) return ((MenuItem) product).getImageUrl();
        if (product instanceof Combo) return ((Combo) product).getImageUrl();
        return null;
    }

    public String getDescription() {
        if (product instanceof MenuItem) return ((MenuItem) product).getDescription();
        if (product instanceof Combo) return ((Combo) product).getDescription();
        return "";
    }

    public double getSubtotal() {
        return getPrice() * quantity;
    }

    // 重写 equals 和 hashCode 以便在List或Map中正确操作 CartItem
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartItem cartItem = (CartItem) o;
        return getId() != null && getId().equals(cartItem.getId()) &&
                productType.equals(cartItem.productType);
    }

    @Override
    public int hashCode() {
        int result = getId() != null ? getId().hashCode() : 0;
        result = 31 * result + productType.hashCode();
        return result;
    }
}