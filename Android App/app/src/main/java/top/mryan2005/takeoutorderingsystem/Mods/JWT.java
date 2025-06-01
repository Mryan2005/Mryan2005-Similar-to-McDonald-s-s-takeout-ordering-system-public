package top.mryan2005.takeoutorderingsystem.Mods;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;

import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * JWT 类用于管理应用程序中的 JSON Web Tokens (JWT)。
 * 它提供了存储、检索和验证 JWT 令牌、刷新令牌、用户 ID 和令牌过期时间的功能。
 * 此类中的所有方法都是静态的，以便于从应用程序的任何位置访问。
 * <p>
 * 注意：必须在使用此类中的任何方法之前通过设置 {@link #context} 字段来初始化 Context。
 * 通常在 Application 类的 {@code onCreate} 方法中完成此操作。
 * </p>
 * <pre>
 * {@code
 * // 在您的 Application 类中：
 * public class MyApplication extends Application {
 *     @Override
 *     public void onCreate() {
 *         super.onCreate();
 *         JWT.context = getApplicationContext();
 *     }
 * }
 * }
 * </pre>
 */
public class JWT {

    /**
     * 全局应用程序上下文。
     * <p>
     * <b>重要提示：</b>此上下文必须在应用程序启动时（例如，在您的 {@code Application} 类的 {@code onCreate} 方法中）进行初始化，
     * 然后才能使用此类中的任何其他方法。
     * </p>
     * <p>示例初始化：</p>
     * <pre>
     * {@code JWT.context = getApplicationContext();}
     * </pre>
     */
    public static Context context;

    private static final String PREF_NAME = "JWT_Auth";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_REFRESH_TOKEN = "refreshToken";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_TOKEN_EXPIRY = "tokenExpiry";

    private static final String TAG = "JWT";

    /**
     * 获取用于解析和格式化 ISO 8601 日期字符串的 SimpleDateFormat 实例。
     * 日期格式为 "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"，时区为 UTC。
     *
     * @return 配置为 ISO 8601 标准的 SimpleDateFormat 实例。
     */
    private static SimpleDateFormat getIso8601DateFormat() {
        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        isoFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        return isoFormat;
    }

    /**
     * 设置 JWT 令牌并将其存储在 SharedPreferences 中。
     * 如果令牌有效且包含 "exp" (过期时间) 声明，则该过期时间将被解析并以 ISO 8601 格式存储。
     *
     * @param token 要设置的 JWT 令牌字符串。如果为 null，则将清除现有令牌和过期时间。
     */
    public static void setToken(String token) {
        if (context == null) {
            Log.e(TAG, "Context is not initialized. Call JWT.context = getApplicationContext() first.");
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_TOKEN, token);

        if (token != null) {
            try {
                String[] parts = token.split("\\.");
                if (parts.length > 1) { // JWT 至少有头部和载荷
                    String payloadString = new String(Base64.decode(parts[1], Base64.URL_SAFE), "UTF-8");
                    JSONObject payload = new JSONObject(payloadString);
                    if (payload.has("exp")) {
                        long expSeconds = payload.getLong("exp");
                        Date expiryDate = new Date(expSeconds * 1000); // 将秒转换为毫秒
                        editor.putString(KEY_TOKEN_EXPIRY, getIso8601DateFormat().format(expiryDate));
                    } else {
                        editor.remove(KEY_TOKEN_EXPIRY); // 如果令牌中没有 exp 字段，则清除旧的过期时间
                    }
                } else {
                    // 令牌格式不正确，也清除过期时间
                    editor.remove(KEY_TOKEN_EXPIRY);
                }
            } catch (Exception e) { // 包括 UnsupportedEncodingException, JSONException 等
                Log.e(TAG, "Failed to parse token expiry: " + e.getMessage());
                editor.remove(KEY_TOKEN_EXPIRY); // 解析失败则清除过期时间
            }
        } else {
            editor.remove(KEY_TOKEN_EXPIRY); // 如果 token 为 null，则清除过期时间
        }
        editor.apply();
    }

    /**
     * 从 SharedPreferences 中获取存储的 JWT 令牌。
     *
     * @return 存储的 JWT 令牌；如果未找到或上下文未初始化，则返回 null。
     */
    public static String getToken() {
        if (context == null) {
            Log.e(TAG, "Context is not initialized.");
            return null;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_TOKEN, null);
    }

    /**
     * 设置刷新令牌并将其存储在 SharedPreferences 中。
     *
     * @param refreshToken 要设置的刷新令牌字符串。
     */
    public static void setRefreshToken(String refreshToken) {
        if (context == null) {
            Log.e(TAG, "Context is not initialized.");
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_REFRESH_TOKEN, refreshToken).apply();
    }

    /**
     * 从 SharedPreferences 中获取存储的刷新令牌。
     *
     * @return 存储的刷新令牌；如果未找到或上下文未初始化，则返回 null。
     */
    public static String getRefreshToken() {
        if (context == null) {
            Log.e(TAG, "Context is not initialized.");
            return null;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_REFRESH_TOKEN, null);
    }

    /**
     * 设置用户 ID 并将其存储在 SharedPreferences 中。
     *
     * @param userId 要设置的用户 ID 字符串。
     */
    public static void setUserId(String userId) {
        if (context == null) {
            Log.e(TAG, "Context is not initialized.");
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_USER_ID, userId).apply();
    }

    /**
     * 从 SharedPreferences 中获取存储的用户 ID。
     *
     * @return 存储的用户 ID；如果未找到或上下文未初始化，则返回 null。
     */
    public static String getUserId() {
        if (context == null) {
            Log.e(TAG, "Context is not initialized.");
            return null;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_ID, null);
    }

    /**
     * 设置令牌的过期时间并将其以 ISO 8601 格式字符串存储在 SharedPreferences 中。
     * 此方法通常由 {@link #setToken(String)} 内部调用，但也可以在需要手动设置过期时间时使用。
     *
     * @param expiryDateString 要设置的过期时间的 ISO 8601 格式字符串。
     */
    public static void setTokenExpiry(String expiryDateString) {
        if (context == null) {
            Log.e(TAG, "Context is not initialized.");
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_TOKEN_EXPIRY, expiryDateString).apply();
    }

    /**
     * 从 SharedPreferences 中获取存储的令牌过期时间（ISO 8601 格式字符串）。
     *
     * @return 存储的过期时间字符串；如果未找到或上下文未初始化，则返回 null。
     */
    public static String getTokenExpiry() {
        if (context == null) {
            Log.e(TAG, "Context is not initialized.");
            return null;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_TOKEN_EXPIRY, null);
    }

    /**
     * 检查用户当前是否已登录。
     * 此方法通过检查是否存在 JWT 令牌来确定登录状态。
     *
     * @return 如果存在令牌，则为 {@code true}，表示用户已登录；否则为 {@code false}。
     *         如果上下文未初始化，也返回 {@code false}。
     */
    public static boolean isLoggedIn() {
        if (context == null) {
            // 虽然 getToken() 也会检查，但在这里提前返回可以避免不必要的 SharedPreferences 访问
            Log.e(TAG, "Context is not initialized for isLoggedIn check.");
            return false;
        }
        return getToken() != null;
    }

    /**
     * 检查当前存储的 JWT 令牌是否仍然有效（即未过期）。
     * 此方法会获取令牌及其存储的过期时间，并比较过期时间与当前时间。
     *
     * @return 如果令牌存在、过期时间存在且令牌尚未过期，则为 {@code true}；
     *         否则（包括令牌不存在、过期时间不存在、过期时间解析失败或上下文未初始化）为 {@code false}。
     */
    public static boolean hasValidToken() {
        if (context == null) {
            Log.e(TAG, "Context is not initialized.");
            return false;
        }
        String token = getToken();
        if (TextUtils.isEmpty(token)) {
            return false; // 没有令牌，自然无效
        }

        String expiryDateString = getTokenExpiry();
        if (TextUtils.isEmpty(expiryDateString)) {
            // 如果没有存储过期时间，但有令牌，可以尝试重新解析
            // 或者认为它无效，取决于业务逻辑。这里简单处理为无效。
            Log.w(TAG, "Token expiry date string is missing, considering token invalid.");
            return false;
        }

        try {
            Date expiryDate = getIso8601DateFormat().parse(expiryDateString);
            return expiryDate != null && expiryDate.after(new Date()); // 检查是否在当前日期之后
        } catch (ParseException e) {
            Log.e(TAG, "Failed to parse token expiry date string: " + expiryDateString, e);
            return false; // 解析失败，视为无效
        }
    }

    /**
     * 用户登出。
     * 此方法会从 SharedPreferences 中清除 JWT 令牌、刷新令牌、用户 ID 和令牌过期时间。
     */
    public static void logout() {
        if (context == null) {
            Log.e(TAG, "Context is not initialized. Cannot perform logout.");
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove(KEY_TOKEN);
        editor.remove(KEY_REFRESH_TOKEN);
        editor.remove(KEY_USER_ID);
        editor.remove(KEY_TOKEN_EXPIRY);
        editor.apply();
    }
}