package top.mryan2005.takeoutorderingsystem;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;

import top.mryan2005.takeoutorderingsystem.Mods.LoginAndRegister;
import android.content.Intent;

public class Register extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        Toolbar toolbar = findViewById(R.id.topBar);
        // 设置 Toolbar 作为 ActionBar
        setSupportActionBar(toolbar);

        // 为导航按钮（返回键）设置点击监听器
        toolbar.setNavigationOnClickListener(v -> {
            // 在这里处理返回按钮的点击事件
            finish();
        });

        TextInputEditText username = findViewById(R.id.accountInput);
        TextInputEditText password = findViewById(R.id.passwordInput);
        TextInputEditText phoneNumber = findViewById(R.id.phoneNumberInput);
        Button registerButton = findViewById(R.id.registerButton);

        registerButton.setOnClickListener(v -> {
            LoginAndRegister loginAndRegister = new LoginAndRegister();

            loginAndRegister.register(username.getText().toString(),
                                      password.getText().toString(),
                                      phoneNumber.getText().toString(),
                    new LoginAndRegister.AuthCallback() {
                @Override
                public void onSuccess(String message) {
                    // 注册成功的处理逻辑
                    Log.i("Register", "注册成功: " + message);

                    // 创建 Intent 并传出数据
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("username", username.getText().toString());
                    resultIntent.putExtra("password", password.getText().toString());
                    setResult(RESULT_OK, resultIntent);

                    finish();
                }

                @Override
                public void onFailure(String error) {
                    // 注册失败的处理逻辑
                    Log.e("Register", "注册失败: " + error);
                }
            });
        });
    }
}