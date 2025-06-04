package top.mryan2005.takeoutorderingsystem;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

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
        // 模拟数据加载
        nicknameTextView.setText("用户昵称");
        phoneTextView.setText("12345678910");
        pointsTextView.setText("150");
        couponsTextView.setText("3");
        giftCardsTextView.setText("2");
    }
}
