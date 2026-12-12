package top.mryan2005.takeoutorderingsystem.Mods;

import android.util.Log;

import androidx.annotation.NonNull;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.*;

public class LoginAndRegister {


    private static final String TAG = "LoginAndRegister";
    private static final String BASE_URL = ApiClient.BASE_URL + "auth/";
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
            jsonBody.put(username.matches("1[3-9][0-9]{9}") ? "phone" : "username", username);
            jsonBody.put("plainPassword", true);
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
                            errorMsg = response.code() == 409 ? "账号或手机号已登记" :
                                    response.code() == 401 ? "账号或密码错误" : "请求失败，请检查输入";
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
                            // 保存data部分中的user的用户信息
                            JSONObject user = data.optJSONObject("UserClass");
                            if (user != null) {
                                String userId = user.optString("id", null);
                                JWT.setUserId(userId); // 存储用户ID
                            } else {
                                Log.w(TAG, "登录响应中未找到 UserClass");
                            }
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

    public void register(String username, String password, String phone, String email, AuthCallback callback) {
        if (JWT.context == null) {
            Log.e(TAG, "JWT Context not initialized. Call JWT.context = getApplicationContext() first.");
            callback.onFailure("内部错误：JWT Context 未初始化");
            return;
        }

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("username", username);
            jsonBody.put("plainPassword", true);
            jsonBody.put("password", password);
            jsonBody.put("phone", phone);
            if (!email.isEmpty()) jsonBody.put("email", email);
        } catch (JSONException e) {
            Log.e(TAG, "创建注册请求体时发生 JSONException", e);
            callback.onFailure("创建请求时出错: " + e.getMessage());
            return;
        }

        submit("register", jsonBody, callback);
    }

    public void requestCode(String email, AuthCallback callback) {
        try {
            submit("sendVerificationCode", new JSONObject().put("email", email), callback);
        } catch (JSONException e) {
            callback.onFailure("邮箱格式有误");
        }
    }

    public void reset(String email, String code, String password, AuthCallback callback) {
        try {
            submit("reset-password", new JSONObject().put("email", email).put("code", code)
                    .put("newPassword", password).put("plainPassword", true), callback);
        } catch (JSONException e) {
            callback.onFailure("请检查输入");
        }
    }

    private void submit(String endpoint, JSONObject form, AuthCallback callback) {
        Request request = new Request.Builder().url(BASE_URL + endpoint)
                .post(RequestBody.create(form.toString(), JSON)).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                callback.onFailure("网络异常，请稍后重试");
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                try (response) {
                    ResponseBody body = response.body();
                    if (body == null) {
                        callback.onFailure("服务器未返回结果");
                        return;
                    }
                    JSONObject result = new JSONObject(body.string());
                    if (response.isSuccessful() && result.optInt("code") == 200) {
                        callback.onSuccess(result.optString("message", "操作成功"));
                    } else {
                        callback.onFailure(result.optString("message", "请检查输入"));
                    }
                } catch (IOException | JSONException e) {
                    callback.onFailure("无法读取服务器响应");
                }
            }
        });
    }
}
