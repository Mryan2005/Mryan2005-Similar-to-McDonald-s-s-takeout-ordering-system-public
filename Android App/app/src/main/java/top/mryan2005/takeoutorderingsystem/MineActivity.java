package top.mryan2005.takeoutorderingsystem;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MineActivity extends AppCompatActivity {

    // 顶部用户信息区域
    private ImageView avatarImageView;
    private TextView nicknameTextView;
    private TextView phoneTextView;

    // 钱包信息区域
    private TextView pointsTextView;
    private TextView couponsTextView;
    private TextView giftCardsTextView;

    // 订单和收藏区域
    private LinearLayout orderLayout;
    private LinearLayout favoritesLayout;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mine); // 对应您的XML布局文件

        // 初始化视图
        initViews();

        // 设置点击监听
        setupClickListeners();

        // 加载数据
        loadUserData();
    }

    private void initViews() {
        // 用户信息区域
        avatarImageView = findViewById(R.id.head); // 需要给XML中的ImageView添加id
        nicknameTextView = findViewById(R.id.name);
        phoneTextView = findViewById(R.id.phone);

        // 钱包信息区域
        pointsTextView = findViewById(R.id.points_num);
        couponsTextView = findViewById(R.id.coupon);
        giftCardsTextView = findViewById(R.id.gift_card);

        // 订单和收藏区域
        orderLayout = findViewById(R.id.order_layout);
        favoritesLayout = findViewById(R.id.favorites_layout);

        // 其他功能项可以通过类似方式初始化
    }

    private void setupClickListeners() {
        // 头像点击
        avatarImageView.setOnClickListener(v -> {
            // 处理头像点击，例如跳转到头像设置页面
        });

        // 订单区域点击
        orderLayout.setOnClickListener(v -> {
            // 跳转到订单列表页面
        });

        // 收藏区域点击
        favoritesLayout.setOnClickListener(v -> {
            // 跳转到收藏列表页面
        });

        // 其他功能项的点击监听可以类似添加
    }

    private void loadUserData() {
        // 这里应该是从网络或本地数据库加载数据
        // 以下是模拟数据

        // 用户基本信息
        nicknameTextView.setText("用户昵称");
        phoneTextView.setText("12345678910");
        // 可以使用Glide或Picasso加载头像
        // Glide.with(this).load("头像URL").into(avatarImageView);

        // 钱包信息
        pointsTextView.setText("150");
        couponsTextView.setText("3");
        giftCardsTextView.setText("2");

        // 实际项目中应该从后端API获取数据
        // fetchDataFromServer();
    }

    private void fetchDataFromServer() {
        // 示例：使用Retrofit进行网络请求
        /*
        ApiService apiService = RetrofitClient.getInstance().create(ApiService.class);
        Call<UserDataResponse> call = apiService.getUserData();

        call.enqueue(new Callback<UserDataResponse>() {
            @Override
            public void onResponse(Call<UserDataResponse> call, Response<UserDataResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    updateUI(response.body());
                }
            }

            @Override
            public void onFailure(Call<UserDataResponse> call, Throwable t) {
                // 处理网络错误
            }
        });
        */
    }

    //private void updateUI(UserDataResponse data) {
        // 根据服务器返回的数据更新UI
        /*
        nicknameTextView.setText(data.getNickname());
        phoneTextView.setText(data.getPhone());
        pointsTextView.setText(String.valueOf(data.getPoints()));
        couponsTextView.setText(String.valueOf(data.getCoupons()));
        giftCardsTextView.setText(String.valueOf(data.getGiftCards()));
        */
    //}

    // 处理返回键按下
    @Override
    public void onBackPressed() {
        // 可以自定义返回行为，例如返回主页而不是退出
        super.onBackPressed();
    }
}
