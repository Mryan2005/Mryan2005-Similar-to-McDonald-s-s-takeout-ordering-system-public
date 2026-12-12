package top.mryan2005.takeoutorderingsystem.Mods;

import com.google.gson.annotations.SerializedName;

public class MenuItem extends Product {
    @SerializedName("category") private String category;
    @SerializedName("isAvailable") private Boolean isAvailable;
    @SerializedName("createdAt") private String createdAt;
    @SerializedName("ingredients") private String ingredients;

    @Override public String getProductType() { return "single"; }
    public String getCategory() { return category; }
    public Boolean getAvailable() { return isAvailable; }
    public String getCreatedAt() { return createdAt; }
    public String getIngredients() { return ingredients; }
}
