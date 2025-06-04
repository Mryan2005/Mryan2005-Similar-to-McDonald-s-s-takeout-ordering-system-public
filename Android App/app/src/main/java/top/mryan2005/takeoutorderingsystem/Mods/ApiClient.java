package top.mryan2005.takeoutorderingsystem.Mods;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class ApiClient {
    // 对于模拟器，本地服务器地址是 10.0.2.2
    // 对于真机，并且手机和电脑在同一个局域网，使用电脑的局域网IP
    // 如果部署到云服务器，则使用云服务器的公网IP或域名
    public static final String BASE_URL = "http://10.0.2.2:8081/"; // 修改为你的后端地址
    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
            Gson gson = new GsonBuilder()
                    .setLenient() // 可选，处理一些不规范的JSON
                    .create();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .build();
        }
        return retrofit;
    }
}