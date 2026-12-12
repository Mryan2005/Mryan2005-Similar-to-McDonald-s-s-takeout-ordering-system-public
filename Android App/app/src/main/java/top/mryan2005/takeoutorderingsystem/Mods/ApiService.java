package top.mryan2005.takeoutorderingsystem.Mods;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import top.mryan2005.takeoutorderingsystem.Mods.OrderRequestDto; // 引入DTO
import top.mryan2005.takeoutorderingsystem.Mods.Order;
import retrofit2.http.Query;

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
    Call<ResponseMessage<Order>> createOrder(@retrofit2.http.Header("Authorization") String authorization, @Body OrderRequestDto orderRequestDto);

    @GET("user/info")
    Call<ResponseMessage<UserInfo>> getUserInfo(@retrofit2.http.Header("Authorization") String authorization, @Query("uid") String uid);

    @GET("user/order/select")
    Call<ResponseMessage<List<Order>>> getUserOrders(@retrofit2.http.Header("Authorization") String authorization, @Query("uid") String uid);

    @retrofit2.http.PUT("order/pay")
    Call<ResponseMessage<Void>> pay(@retrofit2.http.Header("Authorization") String authorization,
                                    @Body java.util.Map<String, Integer> payment);

    @GET("order/watch")
    Call<ResponseMessage<List<OrderItem>>> getOrderItems(@retrofit2.http.Header("Authorization") String authorization, @Query("id") String id);
}