// top.mryan2005.takeoutorderingsystem.Mods.MenuItem.java
package top.mryan2005.takeoutorderingsystem.Mods; // 或你选择的包

import com.google.gson.annotations.SerializedName;
import java.math.BigDecimal; // 如果后端用BigDecimal且需要精确计算，否则用double
import java.time.LocalDateTime; // Gson可能需要TypeAdapter处理LocalDateTime

public class MenuItem {
    @SerializedName("id")
    private Integer id;
    @SerializedName("name")
    private String name;
    @SerializedName("description")
    private String description;
    @SerializedName("price")
    private Double price;
    @SerializedName("category")
    private String category;
    @SerializedName("isAvailable")
    private Boolean isAvailable;
    @SerializedName("imageUrl")
    private String imageUrl;
    @SerializedName("createdAt")
    private String createdAt;
    @SerializedName("updatedAt")
    private String updatedAt;
    @SerializedName("isFeatured")
    private String isFeatured;
    @SerializedName("ingredients")
    private String ingredients;
    // count 字段如果不需要，可以不加

    // Getters and Setters (或者使用Lombok если配置了)
    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Double getPrice() { return price; }
    public String getCategory() { return category; }
    public Boolean getAvailable() { return isAvailable; }
    public String getImageUrl() { return imageUrl; }
    public String getCreatedAt() { return createdAt; }
    public String getIngredients() { return ingredients; }

    // 如果需要显示，可以添加toString()等
}