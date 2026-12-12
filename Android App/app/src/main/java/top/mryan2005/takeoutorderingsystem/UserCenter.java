package top.mryan2005.takeoutorderingsystem;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import top.mryan2005.takeoutorderingsystem.Mods.ApiClient;
import top.mryan2005.takeoutorderingsystem.Mods.ApiService;
import top.mryan2005.takeoutorderingsystem.Mods.JWT;
import top.mryan2005.takeoutorderingsystem.Mods.ResponseMessage;
import top.mryan2005.takeoutorderingsystem.Mods.UserInfo;

public class UserCenter extends Fragment {

    private TextView nicknameTextView;
    private TextView phoneTextView;
    private ApiService apiService;

    public UserCenter() {
        // 必需的空构造函数
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // 加载布局文件
        View view = inflater.inflate(R.layout.activity_user_center, container, false);

        nicknameTextView = view.findViewById(R.id.name);
        phoneTextView = view.findViewById(R.id.phone);
        com.google.android.material.bottomnavigation.BottomNavigationView nav =
                requireActivity().findViewById(R.id.nav_rent_view);
        view.findViewById(R.id.order_layout).setOnClickListener(v -> nav.setSelectedItemId(R.id.nav_order));
        view.findViewById(R.id.help_layout).setOnClickListener(v -> nav.setSelectedItemId(R.id.nav_robot));
        view.findViewById(R.id.signOut).setOnClickListener(v -> ((MainActivity) requireActivity()).signOut());
        apiService = ApiClient.getClient().create(ApiService.class);
        loadUserData();
        return view;
    }

    private void loadUserData() {
        String uid = JWT.getUserId();

        if (uid != null && JWT.hasValidToken()) {
            apiService.getUserInfo("Bearer " + top.mryan2005.takeoutorderingsystem.Mods.JWT.getToken(), uid).enqueue(new Callback<ResponseMessage<UserInfo>>() {
                @Override
                public void onResponse(@NonNull Call<ResponseMessage<UserInfo>> call,
                                       @NonNull Response<ResponseMessage<UserInfo>> response) {
                    if (!isAdded() || getView() == null) return;
                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        ResponseMessage<UserInfo> responseMessage = response.body();
                        UserInfo userInfo = responseMessage.getData(); // 假设ResponseMessage有getData()

                        // 更新 UI
                        nicknameTextView.setText(userInfo.getName());
                        phoneTextView.setText(userInfo.getPhone());
                    } else if (response.code() == 401) {
                        ((MainActivity) requireActivity()).signOut();
                    } else {
                        Toast.makeText(requireContext(), "获取用户信息失败", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResponseMessage<UserInfo>> call, Throwable t) {
                    if (!isAdded() || getView() == null) return;
                    Toast.makeText(requireContext(), "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            ((MainActivity) requireActivity()).showLogin();
        }
    }
}
