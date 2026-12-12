package top.mryan2005.takeoutorderingsystem.Mods;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public abstract class Product implements Serializable {
    @SerializedName("id") private Integer id;
    @SerializedName("name") private String name;
    @SerializedName("description") private String description;
    @SerializedName("price") private Double price;
    @SerializedName("imageUrl") private String imageUrl;

    public abstract String getProductType();
    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Double getPrice() { return price; }
    public String getImageUrl() { return ApiClient.imageUrl(imageUrl); }

    // 单品和套餐的编号各自独立。
    public String cartKey() {
        if (id == null) throw new IllegalArgumentException("商品缺少编号");
        return getProductType() + ":" + id;
    }
}
