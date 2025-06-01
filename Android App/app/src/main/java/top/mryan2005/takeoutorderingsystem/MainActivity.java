package top.mryan2005.takeoutorderingsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.nav_rent_view);
        // 设置项目选中监听器
        if (bottomNavigationView != null) {
            // 设置默认选中项
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                // 使用 if-else if 或者 switch 来处理不同的菜单项点击事件
                if (itemId == R.id.nav_home) {
                    // 处理首页点击事件
                    // 例如：getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new HomeFragment()).commit();
                    return true;
                } else if (itemId == R.id.nav_order) {
                    // 处理订单页点击事件
                    return true;
                } else if (itemId == R.id.nav_robot) {
                    // 跳转到机器人页面
                    // MainActivity.java 片段
                    getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragment_container, new RobotFragment()) // 替换为你的 Fragment
                            .commit();
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    // 跳转到登录页面
                    getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragment_container, new LoginFragment()) // 替换为你的 Fragment
                            .commit();
                    return true;
                }
                return false;
            });
        }
    }

    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNavigationView = findViewById(R.id.nav_rent_view);
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        }
    }
}