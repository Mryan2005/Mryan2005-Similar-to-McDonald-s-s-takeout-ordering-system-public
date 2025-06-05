package top.mryan2005.takeoutorderingsystem.Mods; // 或dto包
public class OrderItemDto {
    private Integer productId;
    private String productType;
    private Integer quantity;
    private Double purchasePrice;
    private Double subtotal;

    // Constructor, Getters, Setters
    public OrderItemDto(Integer productId, String productType, Integer quantity, Double purchasePrice, Double subtotal) {
        this.productId = productId;
        this.productType = productType;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
        this.subtotal = subtotal;
    }
}