package top.mryan2005.takeoutorderingsystem.Mods;

import android.os.Bundle;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * 订单商品项数据模型
 */
public class OrderItem {
    @com.google.gson.annotations.SerializedName(value="productId", alternate={"itemId"})
    private String itemId;      // 商品ID
    private String imageUrl;    // 商品图片URL
    private String productType;
    public String getProductType() { return productType; }

    @com.google.gson.annotations.SerializedName(value="productName", alternate={"name"})
    private String name;        // 商品名称
    @com.google.gson.annotations.SerializedName(value="purchasePrice", alternate={"price"})
    private double price;      // 商品单价（单位：元）
    private int quantity;      // 购买数量
    private String spec;       // 商品规格
    private String itemCode;    // 商品编码

    // 空构造方法（用于JSON解析）
    public OrderItem() {
    }

    // 带参构造方法
    public OrderItem(String itemId, String name, double price, int quantity) {
        this.itemId = itemId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    // Getter & Setter 方法
    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getImageUrl() {
        return ApiClient.imageUrl(imageUrl);
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getSpec() {
        return spec;
    }

    public void setSpec(String spec) {
        this.spec = spec;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    // 计算该商品项总价
    public double getTotalPrice() {
        return price * quantity;
    }


    @NonNull
    @Override
    public String toString() {
        return "OrderItem{" +
                "itemId='" + itemId + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", spec='" + spec + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", itemCode='" + itemCode + '\'' +
                '}';
    }

    public void setArguments(Bundle args) {
    }
}