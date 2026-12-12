package top.mryan2005.takeoutorderingsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import top.mryan2005.takeoutorderingsystem.Mods.LoginAndRegister;

public class LoginFragment extends Fragment {

    @Override
    @Nullable
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_login, container, false);

        EditText usernameField = view.findViewById(R.id.usernameInput);
        EditText passwordField = view.findViewById(R.id.passwordInput);
        Button loginButton = view.findViewById(R.id.loginButton);
        TextView registerText = view.findViewById(R.id.registerText);
        TextView forgetPasswordText = view.findViewById(R.id.forgotPassword);

        registerText.setOnClickListener(v -> {
            // 跳转到注册界面
            Intent intent = new Intent(getActivity(), Register.class);

            startActivity(intent);
        });

        forgetPasswordText.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), ForgetPassword.class));
        });

        loginButton.setOnClickListener(v -> {
            String username = usernameField.getText().toString().trim();
            String password = passwordField.getText().toString();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(getActivity(), "用户名或密码不能为空", Toast.LENGTH_SHORT).show();
                return;
            }

            // 创建 LoginAndRegister 实例
            LoginAndRegister loginAndRegister = new LoginAndRegister();

            // 调用 login 方法
            loginButton.setEnabled(false);
            loginAndRegister.login(username, password, new LoginAndRegister.AuthCallback() {
                @Override
                public void onSuccess(String message) {
                    v.post(() -> {
                        if (!isAdded() || getView() == null) return;
                        loginButton.setEnabled(true);
                        Toast.makeText(getActivity(), message, Toast.LENGTH_SHORT).show();
                        ((MainActivity) requireActivity()).resumeAfterLogin();
                    });
                }

                @Override
                public void onFailure(String error) {
                    v.post(() -> {
                        if (!isAdded() || getView() == null) return;
                        loginButton.setEnabled(true);
                        Toast.makeText(getActivity(), error, Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });

        return view;
    }
}