package top.mryan2005.takeoutorderingsystem;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

public class ForgetPassword extends AppCompatActivity {

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forget_password);
        loadFragment(new InputPhoneNumber());
        Toolbar toolbar = findViewById(R.id.topBar);
        // 设置 Toolbar 作为 ActionBar
        setSupportActionBar(toolbar);

        // 为导航按钮（返回键）设置点击监听器
        toolbar.setNavigationOnClickListener(v -> {
            // 在这里处理返回按钮的点击事件
            finish();
        });
    }
}