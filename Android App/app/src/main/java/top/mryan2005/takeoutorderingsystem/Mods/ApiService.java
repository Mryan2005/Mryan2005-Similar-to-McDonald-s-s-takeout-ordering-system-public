package top.mryan2005.takeoutorderingsystem.Mods;

import android.app.DownloadManager;

import androidx.core.location.LocationRequestCompat;

import java.util.List;

import okhttp3.Call;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApiService {

    @GET("public/home/newest-menu-items")
    Call<ResponseMessage<List<MenuItem>>> getNewestMenuItems();

    @GET("public/home/discounts")
    Call<ResponseMessage<List<Discount>>> getDiscounts();

    @GET("user/info")
    Call<ResponseMessage<UserInfo>> getUserInfo(@Query("uid") String uid);

    @GET("user/order/select")
    Call<ResponseMessage<List<Order>>> getUserOrders(@Query("uid") String uid);

    @Get("order/watch")
    Call<ResponseMessage<List<OrderItem>>> getOrderItems(@Query("id") String id);
}