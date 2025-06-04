package top.mryan2005.takeoutorderingsystem;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import java.util.ArrayList;
import java.util.List;

import top.mryan2005.takeoutorderingsystem.Mods.JWT;

public class MainActivity extends AppCompatActivity {

    private ActivityResultLauncher<String[]> multiplePermissionLauncher;
    private int currentFragmentId = R.id.nav_home;

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d("Permission", "READ_EXTERNAL_STORAGE 权限已授予");
            } else {
                Log.d("Permission", "READ_EXTERNAL_STORAGE 权限被拒绝");
            }
        }
    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadFragment(new RobotFragment());
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        JWT.context = getApplicationContext();
        multiplePermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                permissions -> {
                    boolean allGranted = true;
                    for (String permission : permissions.keySet()) {
                        boolean isGranted = permissions.get(permission);
                        allGranted = allGranted && isGranted;
                        Log.d("PermissionResult", "权限: " + permission + " 授予状态: " + isGranted);
                        if (!isGranted) {
                            Toast.makeText(this, "权限被拒绝: " + permission, Toast.LENGTH_SHORT).show();
                        }
                    }
                    if (allGranted) {
                        Toast.makeText(this, "所有权限已授予", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "应用需要存储权限才能正常工作", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 检查并请求权限
        checkAndRequestPermissions();

        BottomNavigationView bottomNavigationView = findViewById(R.id.nav_rent_view);
        // 设置项目选中监听器
        if (bottomNavigationView != null) {
            // 设置默认选中项
            bottomNavigationView.setSelectedItemId(currentFragmentId);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                // 使用 if-else if 或者 switch 来处理不同的菜单项点击事件
                if (itemId == R.id.nav_home) {
                    // 处理首页点击事件
                    currentFragmentId = itemId;
                    loadFragment(new Index());
                    return true;
                } else if (itemId == R.id.nav_order) {
                    // 处理订单页点击事件
                    currentFragmentId = itemId;
                } else if (itemId == R.id.nav_menu) {
                    // 跳转到菜单页面
                    currentFragmentId = itemId;
                    loadFragment(new MenuFragment());
                } else if (itemId == R.id.nav_robot) {
                    // 跳转到机器人页面
                    // MainActivity.java 片段
                    currentFragmentId = itemId;
                    loadFragment(new RobotFragment());
                } else if (itemId == R.id.nav_profile) {
                    // 跳转到登录页面
                    currentFragmentId = itemId;
                    // 检查 token 是否有效
                    if (JWT.hasValidToken()) {
                        // 如果 token 有效，加载用户中心
                        loadFragment(new UserCenter());
                    } else {
                        // 如果 token 无效，加载登录界面
                        loadFragment(new LoginFragment());
                    }
                    return true;
                }
                return false;
            });
        }
    }

    private void checkAndRequestPermissions() {
        List<String> permissionsToRequest = new ArrayList<>();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.MANAGE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.MANAGE_EXTERNAL_STORAGE);
        }

        if (!permissionsToRequest.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("权限请求")
                    .setMessage("应用需要访问您的存储空间以保存和读取文件。请授予权限以继续使用。")
                    .setPositiveButton("授予权限", (dialog, which) -> {
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                            Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                            intent.setData(Uri.parse("package:" + getPackageName()));
                            try {
                                startActivity(intent);
                            } catch (Exception e) {
                                Log.e("PermissionCheck", "无法打开权限设置页面", e);
                                Toast.makeText(this, "请手动授予存储权限", Toast.LENGTH_LONG).show();
                            }
                        } else {
                            multiplePermissionLauncher.launch(permissionsToRequest.toArray(new String[0]));
                        }
                    })
                    .setNegativeButton("拒绝", (dialog, which) -> {
                        Toast.makeText(this, "权限被拒绝，某些功能可能无法正常使用。", Toast.LENGTH_LONG).show();
                    })
                    .setCancelable(false)
                    .show();
        } else {
            Log.d("PermissionCheck", "所有权限已授予");
        }
    }

    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNavigationView = findViewById(R.id.nav_rent_view);
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(currentFragmentId);
        }
    }
}