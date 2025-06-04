package top.mryan2005.takeoutorderingsystem.Mods;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import top.mryan2005.takeoutorderingsystem.Mods.OrderRequestDto; // 引入DTO
import top.mryan2005.takeoutorderingsystem.Mods.Order;

public interface ApiService {

    @GET("public/home/newest-menu-items")
    Call<ResponseMessage<List<MenuItem>>> getNewestMenuItems();

    @GET("public/home/discounts")
    Call<ResponseMessage<List<Discount>>> getDiscounts();

    @GET("public/products/menu-items")
    Call<ResponseMessage<List<MenuItem>>> getAllAvailableMenuItems();

    @GET("public/products/combos")
    Call<ResponseMessage<List<Combo>>> getAllAvailableCombos();

    @POST("public/orders/create")
    Call<ResponseMessage<Order>> createOrder(@Body OrderRequestDto orderRequestDto);
}