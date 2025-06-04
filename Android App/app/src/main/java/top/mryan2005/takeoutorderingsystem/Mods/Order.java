// top.mryan2005.takeoutorderingsystem.Mods.Order.java (前端POJO)
package top.mryan2005.takeoutorderingsystem.Mods;
import com.google.gson.annotations.SerializedName;
// 根据后端返回的Order结构创建，这里是一个简化版示例
public class Order {
    @SerializedName("id")
    private Integer id;
    @SerializedName("status")
    private String status;
    @SerializedName("totalPrice")
    private Double totalPrice;
    // ... 其他你关心的字段

    public Integer getId() { return id; }
    public String getStatus() { return status; }
    public Double getTotalPrice() { return totalPrice; }
}