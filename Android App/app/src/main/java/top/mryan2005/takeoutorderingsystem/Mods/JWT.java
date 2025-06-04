package top.mryan2005.takeoutorderingsystem.Mods;

import android.app.Application;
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
 * 改进后的 JWT 类，用于管理 JSON Web Tokens (JWT)。
 */
public class JWT {

    public static Context context;

    private static final String PREF_NAME = "JWT_Auth";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_REFRESH_TOKEN = "refreshToken";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_TOKEN_EXPIRY = "tokenExpiry";

    private static final String TAG = "JWT";

    private static SimpleDateFormat getIso8601DateFormat() {
        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        isoFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        return isoFormat;
    }

    public static void setToken(String token) {
        if (!isContextInitialized()) return;

        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_TOKEN, token);

        if (token != null) {
            try {
                String[] parts = token.split("\\.");
                if (parts.length > 1) {
                    String payloadString = new String(Base64.decode(parts[1], Base64.URL_SAFE), "UTF-8");
                    JSONObject payload = new JSONObject(payloadString);
                    if (payload.has("exp")) {
                        long expSeconds = payload.getLong("exp");
                        Date expiryDate = new Date(expSeconds * 1000);
                        editor.putString(KEY_TOKEN_EXPIRY, getIso8601DateFormat().format(expiryDate));
                    } else {
                        editor.remove(KEY_TOKEN_EXPIRY);
                    }
                } else {
                    editor.remove(KEY_TOKEN_EXPIRY);
                }
            } catch (Exception e) {
                Log.e(TAG, "Failed to parse token expiry: " + e.getMessage(), e);
                editor.remove(KEY_TOKEN_EXPIRY);
            }
        } else {
            editor.remove(KEY_TOKEN_EXPIRY);
        }
        editor.apply();
    }

    public static String getToken() {
        if (!isContextInitialized()) return null;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_TOKEN, null);
    }

    public static void setRefreshToken(String refreshToken) {
        if (!isContextInitialized()) return;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_REFRESH_TOKEN, refreshToken).apply();
    }

    public static String getRefreshToken() {
        if (!isContextInitialized()) return null;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_REFRESH_TOKEN, null);
    }

    public static void setUserId(String userId) {
        if (!isContextInitialized()) return;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_USER_ID, userId).apply();
    }

    public static String getUserId() {
        // 方案1：从SharedPreferences直接获取
        String uid = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getString(KEY_USER_ID, null);
        if (uid != null) return uid;

        return null;
    }

    public static String getAccountFromToken() {
        String token = getToken();
        if (token == null) return null;

        try {
            String[] parts = token.split("\\.");
            String payload = new String(Base64.decode(parts[1], Base64.URL_SAFE), "UTF-8");
            JSONObject json = new JSONObject(payload);
            return json.getString("sub"); // 返回账号"900001"
        } catch (Exception e) {
            Log.e(TAG, "Token解析失败", e);
            return null;
        }
    }
    public static void setTokenExpiry(String expiryDateString) {
        if (!isContextInitialized()) return;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_TOKEN_EXPIRY, expiryDateString).apply();
    }

    public static String getTokenExpiry() {
        if (!isContextInitialized()) return null;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_TOKEN_EXPIRY, null);
    }

    public static boolean isLoggedIn() {
        return isContextInitialized() && getToken() != null;
    }

    public static boolean hasValidToken() {
        if (!isContextInitialized()) return false;

        String token = getToken();
        if (TextUtils.isEmpty(token)) return false;

        String expiryDateString = getTokenExpiry();
        if (TextUtils.isEmpty(expiryDateString)) {
            Log.w(TAG, "Token expiry date string is missing, considering token invalid.");
            return false;
        }

        try {
            Date expiryDate = getIso8601DateFormat().parse(expiryDateString);
            return expiryDate != null && expiryDate.after(new Date());
        } catch (ParseException e) {
            Log.e(TAG, "Failed to parse token expiry date string: " + expiryDateString, e);
            return false;
        }
    }

    public static void logout() {
        if (!isContextInitialized()) return;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear().apply();
    }

    private static boolean isContextInitialized() {
        if (context == null) {
            Log.e(TAG, "Context is not initialized. Call JWT.context = getApplicationContext() first.");
            return false;
        }
        return true;
    }
}