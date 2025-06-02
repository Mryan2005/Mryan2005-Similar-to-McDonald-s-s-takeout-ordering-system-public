package top.mryan2005.takeoutorderingsystem;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class OrderformActivity extends AppCompatActivity {

    // 订单信息区域
    private TextView orderStatusText;
    private ImageView item1Image;
    private ImageView item2Image;
    private TextView totalPriceText;
    private TextView itemCountText;

    // 按钮区域
    private Button invoiceButton;
    private Button reorderButton;

    // 底部导航
    private int currentFragmentId = R.id.nav_home;

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        loadFragment(new RobotFragment());
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_form); // 对应您的XML布局文件

        // 初始化视图
        initViews();

        // 设置点击监听
        setupClickListeners();

        // 加载订单数据
        loadOrderData();
    }

    private void initViews() {

        // 订单信息区域
        orderStatusText = findViewById(R.id.order_status); // 需要给状态TextView添加id
        item1Image = findViewById(R.id.item1);
        item2Image = findViewById(R.id.item2);
        totalPriceText = findViewById(R.id.price); // 需要给价格TextView添加id
        itemCountText = findViewById(R.id.item_count); // 需要给数量TextView添加id

        // 按钮区域
        invoiceButton = findViewById(R.id.invoice_button); // 需要给开发票按钮添加id
        reorderButton = findViewById(R.id.reorder_button); // 需要给再来一单按钮添加id

    }

    private void setupClickListeners() {
        // 开发票按钮点击
        invoiceButton.setOnClickListener(v -> {
            // 跳转到发票申请页面
            // Intent intent = new Intent(this, InvoiceActivity.class);
            // startActivity(intent);
        });

        // 再来一单按钮点击
        reorderButton.setOnClickListener(v -> {
            // 执行再来一单逻辑
            reorderItems();
        });

        // 商品图片点击
        item1Image.setOnClickListener(v -> {
            // 跳转到商品详情
            // showItemDetail(1);
        });

        item2Image.setOnClickListener(v -> {
            // 跳转到商品详情
            // showItemDetail(2);
        });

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
                    return true;
                } else if (itemId == R.id.nav_robot) {
                    // 跳转到机器人页面
                    // MainActivity.java 片段
                    currentFragmentId = itemId;
                    loadFragment(new RobotFragment());
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    // 跳转到登录页面
                    currentFragmentId = itemId;
                    loadFragment(new LoginFragment());
                    return true;
                }
                return false;
            });
        }
    }

    private void loadOrderData() {
        // 这里应该是从Intent或本地数据库加载订单数据
        // 以下是模拟数据

        // 设置订单状态
        orderStatusText.setText(getString(R.string.order_success));

        // 设置商品图片
        // 实际项目中应该使用Glide或Picasso加载图片
        // Glide.with(this).load("商品1图片URL").into(item1Image);
        // Glide.with(this).load("商品2图片URL").into(item2Image);

        // 设置价格和数量
        totalPriceText.setText("￥13.9");
        itemCountText.setText("共2件");

        // 实际项目中应该从API获取数据
        // fetchOrderDataFromServer();
    }

    private void reorderItems() {
        // 实现再来一单逻辑
        // 1. 将商品重新加入购物车
        // 2. 跳转到结算页面

        // 示例代码:
        // CartManager.addItemsFromLastOrder();
        // Intent intent = new Intent(this, CheckoutActivity.class);
        // startActivity(intent);
        // finish();
    }

    private void fetchOrderDataFromServer() {
        // 示例：使用Retrofit获取订单详情
        /*
        String orderId = getIntent().getStringExtra("order_id");
        ApiService apiService = RetrofitClient.getInstance().create(ApiService.class);
        Call<OrderDetailResponse> call = apiService.getOrderDetail(orderId);

        call.enqueue(new Callback<OrderDetailResponse>() {
            @Override
            public void onResponse(Call<OrderDetailResponse> call, Response<OrderDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    updateOrderUI(response.body());
                }
            }

            @Override
            public void onFailure(Call<OrderDetailResponse> call, Throwable t) {
                // 处理网络错误
                showErrorToast("加载订单失败");
            }
        });
        */
    }

    //private void updateOrderUI(OrderDetailResponse order) {
        // 根据服务器返回的数据更新UI
        /*
        orderStatusText.setText(order.getStatus());
        totalPriceText.setText(String.format("￥%.2f", order.getTotalPrice()));
        itemCountText.setText(String.format("共%d件", order.getItemCount()));

        // 加载商品图片
        if (order.getItems().size() > 0) {
            Glide.with(this).load(order.getItems().get(0).getImageUrl()).into(item1Image);
        }
        if (order.getItems().size() > 1) {
            Glide.with(this).load(order.getItems().get(1).getImageUrl()).into(item2Image);
        }
        */
    //}

    @Override
    public void onBackPressed() {
        // 可以自定义返回行为
        super.onBackPressed();
    }
}