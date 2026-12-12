package top.mryan2005.takeoutorderingsystem;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import top.mryan2005.takeoutorderingsystem.Mods.LoginAndRegister;

public class ForgetPassword extends AppCompatActivity {
    private final LoginAndRegister api = new LoginAndRegister();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_forget_password);
        Toolbar toolbar = findViewById(R.id.topBar);
        toolbar.setNavigationOnClickListener(v -> finish());

        EditText email = findViewById(R.id.recoveryEmail);
        EditText code = findViewById(R.id.emailCode);
        EditText secret = findViewById(R.id.newSecret);
        Button send = findViewById(R.id.sendCode);
        Button reset = findViewById(R.id.confirmRecovery);
        send.setOnClickListener(v -> {
            String address = email.getText().toString().trim();
            if (!Patterns.EMAIL_ADDRESS.matcher(address).matches()) {
                email.setError("请检查邮箱地址");
                return;
            }
            send.setEnabled(false);
            api.requestCode(address, callback(send, false));
        });
        reset.setOnClickListener(v -> {
            String address = email.getText().toString().trim();
            String pin = code.getText().toString();
            String password = secret.getText().toString();
            if (!Patterns.EMAIL_ADDRESS.matcher(address).matches()) email.setError("请检查邮箱地址");
            else if (!pin.matches("[0-9]{6}")) code.setError("请输入 6 位验证码");
            else if (password.trim().length() < 6) secret.setError("密码至少 6 位");
            else {
                reset.setEnabled(false);
                api.reset(address, pin, password, callback(reset, true));
            }
        });
    }

    private LoginAndRegister.AuthCallback callback(Button button, boolean reset) {
        return new LoginAndRegister.AuthCallback() {
            public void onSuccess(String message) { complete(message, true); }
            public void onFailure(String message) { complete(message, false); }
            private void complete(String message, boolean success) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    Toast.makeText(ForgetPassword.this, message, Toast.LENGTH_LONG).show();
                    if (success && reset) finish();
                    else if (success) button.postDelayed(() -> button.setEnabled(true), 60000);
                    else button.setEnabled(true);
                });
            }
        };
    }
}
