package top.mryan2005.takeoutorderingsystem.Mods;

import android.util.Log;

import androidx.annotation.NonNull;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.*;

public class LoginAndRegister {


    private static final String TAG = "LoginAndRegister";
    // 注意: 如果在 Android 模拟器上运行，并且服务器在宿主机上，
// 通常应使用 http://10.0.2.2:8081 而不是 http://127.0.0.1:8081
// 这里根据你的要求使用 127.0.0.1
    private static final String BASE_URL = "http://127.0.0.1:8081/auth/"; // 假设 API 路径前缀
    private final OkHttpClient client = new OkHttpClient();
    public static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public interface AuthCallback {
        void onSuccess(String message);

        void onFailure(String error);
    }

    public void login(String username, String password, AuthCallback callback) {
        if (JWT.context == null) {
            Log.e(TAG, "JWT Context not initialized. Call JWT.context = getApplicationContext() first.");
            callback.onFailure("内部错误：JWT Context 未初始化");
            return;
        }

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("username", username); // 后端期望的字段名
            jsonBody.put("password", password); // 后端期望的字段名
        } catch (JSONException e) {
            Log.e(TAG, "创建登录请求体时发生 JSONException", e);
            callback.onFailure("创建请求时出错: " + e.getMessage());
            return;
        }

        RequestBody body = RequestBody.create(jsonBody.toString(), JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "login") // 假设登录端点是 /api/auth/login
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.e(TAG, "登录请求失败", e);
                callback.onFailure("登录失败: " + e.getMessage());
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                try (ResponseBody responseBody = response.body()) {
                    if (!response.isSuccessful() || responseBody == null) {
                        String errorMsg = "登录失败";
                        if (responseBody != null) {
                            errorMsg += ": " + responseBody.string() + " (代码: " + response.code() + ")";
                        } else {
                            errorMsg += " (代码: " + response.code() + ")";
                        }
                        Log.e(TAG, "登录不成功: " + errorMsg);
                        callback.onFailure(errorMsg);
                        return;
                    }

                    String responseBodyString = responseBody.string();
                    JSONObject jsonResponse = new JSONObject(responseBodyString);

                    // 提取 data 对象中的 token
                    JSONObject data = jsonResponse.optJSONObject("data");
                    if (data != null) {
                        String token = data.optString("token", null);
                        if (token != null) {
                            JWT.setToken(token); // 存储 token
                            callback.onSuccess("登录成功");
                            return;
                        }
                    }

                    Log.w(TAG, "登录响应中未找到 token");
                    callback.onFailure("登录失败：服务器响应中未包含 token。");

                } catch (JSONException e) {
                    Log.e(TAG, "解析登录响应时发生 JSONException", e);
                    callback.onFailure("解析服务器响应时出错: " + e.getMessage());
                } catch (IOException e) {
                    Log.e(TAG, "读取登录响应体时发生 IOException", e);
                    callback.onFailure("读取服务器响应时出错: " + e.getMessage());
                }
            }
        });
    }

    public void register(String username, String password, String email, AuthCallback callback) {
        // 假设注册需要用户名、密码和邮箱。根据你的 API 调整参数。
        if (JWT.context == null) {
            Log.e(TAG, "JWT Context not initialized. Call JWT.context = getApplicationContext() first.");
            callback.onFailure("内部错误：JWT Context 未初始化");
            return;
        }

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("username", username);
            jsonBody.put("password", password);
            jsonBody.put("email", email); // 示例字段，根据你的 API 调整
        } catch (JSONException e) {
            Log.e(TAG, "创建注册请求体时发生 JSONException", e);
            callback.onFailure("创建请求时出错: " + e.getMessage());
            return;
        }

        RequestBody body = RequestBody.create(jsonBody.toString(), JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "register") // 假设注册端点是 /api/auth/register
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.e(TAG, "注册请求失败", e);
                callback.onFailure("注册失败: " + e.getMessage());
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                try (ResponseBody responseBody = response.body()) {
                    if (!response.isSuccessful() || responseBody == null) {
                        String errorMsg = "注册失败";
                        if (responseBody != null) {
                            errorMsg += ": " + responseBody.string() + " (代码: " + response.code() + ")";
                        } else {
                            errorMsg += " (代码: " + response.code() + ")";
                        }
                        Log.e(TAG, "注册不成功: " + errorMsg);
                        callback.onFailure(errorMsg);
                        return;
                    }

                    String responseBodyString = responseBody.string();
                    // 假设注册成功仅返回成功消息。
                    // 如果注册后自动登录并返回 token，请取消注释以下代码并进行相应调整：
                /*
                try {
                    JSONObject jsonResponse = new JSONObject(responseBodyString);
                    String token = jsonResponse.optString("token", null);
                    if (token != null) {
                        JWT.setToken(token);
                        String refreshToken = jsonResponse.optString("refreshToken", null);
                        String userId = jsonResponse.optString("userId", null);
                        if (refreshToken != null) JWT.setRefreshToken(refreshToken);
                        if (userId != null) JWT.setUserId(userId);
                        callback.onSuccess("注册成功并已登录。");
                    } else {
                        callback.onSuccess("注册成功。请登录。");
                    }
                } catch (JSONException e) {
                    Log.e(TAG, "解析注册响应时发生 JSONException", e);
                    callback.onSuccess("注册成功，但解析响应时出错。请尝试登录。");
                }
                */
                    callback.onSuccess("注册成功。请登录。"); // 或者从 responseBodyString 中获取更具体的消息

                } catch (IOException e) {
                    Log.e(TAG, "读取注册响应体时发生 IOException", e);
                    callback.onFailure("读取服务器响应时出错: " + e.getMessage());
                }
            }
        });
    }
}