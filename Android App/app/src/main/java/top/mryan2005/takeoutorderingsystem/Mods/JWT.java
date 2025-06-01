package top.mryan2005.takeoutorderingsystem.Mods;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Map;

public class JWT {
    public static Context context;

    public static Map<String, String> getToken() {
        SharedPreferences prefs = context.getSharedPreferences("JWT_Auth", Context.MODE_PRIVATE);
        Map<String, String> tokens = (Map<String, String>) prefs.getAll();
        return tokens;
    }

    public static void setToken(Map<String, String> tokens) {
        SharedPreferences prefs = context.getSharedPreferences("JWT_Auth", Context.MODE_PRIVATE);
        for(Map.Entry<String, String> entry : tokens.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            prefs.edit().putString(key, value).apply();
        }
    }
}
