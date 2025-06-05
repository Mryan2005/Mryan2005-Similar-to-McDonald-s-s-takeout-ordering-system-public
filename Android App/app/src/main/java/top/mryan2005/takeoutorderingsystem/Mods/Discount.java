package top.mryan2005.takeoutorderingsystem.Mods;

import com.google.gson.annotations.SerializedName;

public class Discount {
    @SerializedName("id")
    private Integer id;
    @SerializedName("name")
    private String name;
    @SerializedName("description")
    private String description;
    @SerializedName("limit") // 匹配后端JSON的字段名
    private Double limitAmount;
    @SerializedName("value")
    private Double value;

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Double getLimitAmount() { return limitAmount; }
    public Double getValue() { return value; }
}