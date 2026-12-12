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

    // 后端本地调试时返回宿主机的回环地址，模拟器需通过 API 的主机访问。
    public static String imageUrl(String value) {
        if (value == null || value.isEmpty()) return value;
        for (String host : new String[]{"http://127.0.0.1:8081/", "http://localhost:8081/"}) {
            if (value.startsWith(host)) return BASE_URL + value.substring(host.length());
        }
        if (value.startsWith("http://") || value.startsWith("https://")) return value;
        String path = value.startsWith("/") ? value.substring(1) : value;
        return BASE_URL + (path.startsWith("uploads/") ? path : "uploads/" + path);
    }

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