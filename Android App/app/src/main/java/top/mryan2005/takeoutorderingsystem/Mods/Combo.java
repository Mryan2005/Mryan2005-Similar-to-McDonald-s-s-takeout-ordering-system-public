package top.mryan2005.takeoutorderingsystem.Mods;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
public class Combo implements Serializable{
    @SerializedName("id") private Integer id;
    @SerializedName("name") private String name;
    @SerializedName("description") private String description;
    @SerializedName("price") private Double price;
    @SerializedName("imageUrl") private String imageUrl;

    // Getters
    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Double getPrice() { return price; }
    public String getImageUrl() { return ApiClient.imageUrl(imageUrl); }
}