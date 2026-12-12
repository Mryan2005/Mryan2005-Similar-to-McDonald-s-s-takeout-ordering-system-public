package top.mryan2005.takeoutorderingsystem.Mods;

public final class CartItem {
    private final Product product;
    private final int quantity;

    public CartItem(Product product, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("商品数量必须大于零");
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public String getName() { return product.getName(); }
    public double getSubtotal() { return product.getPrice() * quantity; }
}
