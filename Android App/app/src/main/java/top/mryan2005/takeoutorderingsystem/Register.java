package top.mryan2005.takeoutorderingsystem;

import android.os.Bundle;
import android.widget.Button;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;

import top.mryan2005.takeoutorderingsystem.Mods.LoginAndRegister;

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
        TextInputEditText email = findViewById(R.id.emailInput);
        Button registerButton = findViewById(R.id.registerButton);

        registerButton.setOnClickListener(v -> {
            String account = String.valueOf(username.getText()).trim();
            String secret = String.valueOf(password.getText());
            String phone = String.valueOf(phoneNumber.getText()).trim();
            if (account.isEmpty() || secret.trim().length() < 6 || !phone.matches("1[3-9][0-9]{9}")) {
                android.widget.Toast.makeText(this, "请输入账号、至少六位的密码和有效手机号", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            String address = String.valueOf(email.getText()).trim();
            if (!address.isEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(address).matches()) {
                email.setError("请检查邮箱地址");
                return;
            }
            registerButton.setEnabled(false);
            new LoginAndRegister().register(account, secret, phone, address,
                    new LoginAndRegister.AuthCallback() {
                @Override
                public void onSuccess(String message) {
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        android.widget.Toast.makeText(Register.this, message, android.widget.Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }

                @Override
                public void onFailure(String error) {
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        registerButton.setEnabled(true);
                        android.widget.Toast.makeText(Register.this, error, android.widget.Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });
    }
}