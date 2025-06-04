package top.mryan2005.takeoutorderingsystem;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import top.mryan2005.takeoutorderingsystem.Mods.ApiClient;
import top.mryan2005.takeoutorderingsystem.Mods.ApiService;
import top.mryan2005.takeoutorderingsystem.Mods.JWT;
import top.mryan2005.takeoutorderingsystem.Mods.ResponseMessage;
import top.mryan2005.takeoutorderingsystem.Mods.UserInfo;

public class UserCenter extends Fragment {

    // 视图组件
    private ImageView avatarImageView;
    private TextView nicknameTextView;
    private TextView phoneTextView;
    private TextView pointsTextView;
    private TextView couponsTextView;
    private TextView giftCardsTextView;
    private LinearLayout orderLayout;
    private LinearLayout favoritesLayout;

    private ApiService apiService;

    public UserCenter() {
        // 必需的空构造函数
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // 加载布局文件
        View view = inflater.inflate(R.layout.activity_user_center, container, false);

        // 初始化视图
        initViews(view);

        // 设置点击监听
        setupClickListeners();

        apiService = ApiClient.getClient().create(ApiService.class);

        // 加载数据
        loadUserData();

        return view;
    }

    private void initViews(View view) {
        // 用户信息区域
        avatarImageView = view.findViewById(R.id.head);
        nicknameTextView = view.findViewById(R.id.name);
        phoneTextView = view.findViewById(R.id.phone);

        // 钱包信息区域
        pointsTextView = view.findViewById(R.id.points_num);
        couponsTextView = view.findViewById(R.id.coupon);
        giftCardsTextView = view.findViewById(R.id.gift_card);

        // 订单和收藏区域
        orderLayout = view.findViewById(R.id.order_layout);
        favoritesLayout = view.findViewById(R.id.favorites_layout);
    }

    private void setupClickListeners() {
        avatarImageView.setOnClickListener(v -> {
            // 处理头像点击
        });

        orderLayout.setOnClickListener(v -> {
            // 跳转到订单列表
        });

        favoritesLayout.setOnClickListener(v -> {
            // 跳转到收藏列表
        });
    }

    private void loadUserData() {
        String uid = JWT.getUserId();

        uid="1";//目前拿不到token，放个测试样例
        if (uid != null) {
            apiService.getUserInfo(uid).enqueue(new Callback<ResponseMessage<UserInfo>>() {
                @Override
                public void onResponse(@NonNull Call<ResponseMessage<UserInfo>> call,
                                       @NonNull Response<ResponseMessage<UserInfo>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        ResponseMessage<UserInfo> responseMessage = response.body();
                        UserInfo userInfo = responseMessage.getData(); // 假设ResponseMessage有getData()

                        // 更新 UI
                        nicknameTextView.setText(userInfo.getName());
                        phoneTextView.setText(userInfo.getPhone());
                        pointsTextView.setText("150");
                        couponsTextView.setText("3");
                        giftCardsTextView.setText("2");
                    } else {
                        Toast.makeText(requireContext(), "获取用户信息失败", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResponseMessage<UserInfo>> call, Throwable t) {
                    Toast.makeText(requireContext(), "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(requireContext(), "无法从 token 中提取 uid", Toast.LENGTH_SHORT).show();
        }
    }
    // 示例方法，实际可能需要更复杂的解码逻辑
    private String decodeUidFromToken(String token) {
        // 这里可以使用 JWT 解码库或者自定义解析逻辑
        // 例如，使用 jwt-decode 库：
        // JWT jwt = new JWT(token);
        // String uid = jwt.getClaim("uid").asString();
        // 以下为简单模拟，假设 token 格式为 "uid:123"
        try {
            String[] parts = token.split(":");
            if (parts.length > 1) {
                return parts[1];
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
