package top.mryan2005.takeoutorderingsystem.Mods;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {

    @GET("public/home/newest-menu-items")
    Call<ResponseMessage<List<MenuItem>>> getNewestMenuItems();

    @GET("public/home/discounts")
    Call<ResponseMessage<List<Discount>>> getDiscounts();
}