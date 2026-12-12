// top.mryan2005.takeoutorderingsystem.Mods.MenuItem.java
package top.mryan2005.takeoutorderingsystem.Mods;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class MenuItem implements Serializable{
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


    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Double getPrice() { return price; }
    public String getCategory() { return category; }
    public Boolean getAvailable() { return isAvailable; }
    public String getImageUrl() { return ApiClient.imageUrl(imageUrl); }
    public String getCreatedAt() { return createdAt; }
    public String getIngredients() { return ingredients; }

}