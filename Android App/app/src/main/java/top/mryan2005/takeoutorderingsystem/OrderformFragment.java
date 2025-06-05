package top.mryan2005.takeoutorderingsystem;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

import top.mryan2005.takeoutorderingsystem.Mods.ApiClient;
import top.mryan2005.takeoutorderingsystem.Mods.ApiService;
import top.mryan2005.takeoutorderingsystem.Mods.JWT;
import top.mryan2005.takeoutorderingsystem.Mods.Order;
import top.mryan2005.takeoutorderingsystem.Mods.OrderItem;
import top.mryan2005.takeoutorderingsystem.Mods.ResponseMessage;

public class OrderformFragment extends Fragment {

    // 订单信息区域
    private TextView orderStatusText;
    private ImageView item1Image;
    private ImageView item2Image;
    private TextView totalPriceText;
    private TextView itemCountText;

    // 按钮区域
    private Button invoiceButton;
    private Button reorderButton;

    private ApiService apiService;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_order_form, container, false);
        initViews(view);
        apiService = ApiClient.getClient().create(ApiService.class);
        apiService.getUserOrders(JWT.getUserId());
        setupClickListeners();
        loadOrderData(); // 改为从后端加载数据
        Log.d("OrderformFragment", "onCreateView called");
        return view;
    }

    private void setupClickListeners() {
        //invoiceButton.setOnClickListener(v -> {
        //Intent intent = new Intent(requireActivity(), InvoiceActivity.class);
        //startActivity(intent);
        //});
    }

    private void initViews(View rootView) {
        orderStatusText = rootView.findViewById(R.id.order_status);
        item1Image = rootView.findViewById(R.id.item1);
        item2Image = rootView.findViewById(R.id.item2);
        totalPriceText = rootView.findViewById(R.id.price);
        itemCountText = rootView.findViewById(R.id.item_count);
        invoiceButton = rootView.findViewById(R.id.invoice_button);
        reorderButton = rootView.findViewById(R.id.reorder_button);
    }

    private void loadOrderData() {
        // 1. 获取用户ID
        String uid = JWT.getUserId();

        if (uid == null || uid.isEmpty()) {
            Toast.makeText(requireContext(), "用户未登录", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. 显示加载状态
        showLoadingState();

        // 3. 请求订单数据
        apiService.getUserOrders(uid).enqueue(new Callback<ResponseMessage<List<Order>>>() {
            @Override
            public void onResponse(@NonNull Call<ResponseMessage<List<Order>>> call,
                                   @NonNull Response<ResponseMessage<List<Order>>> response) {

                if (!isAdded()) return;

                if (response.isSuccessful() && response.body() != null) {
                    List<Order> orders = response.body().getData();

                    if (orders == null || orders.isEmpty()) {
                        showEmptyState("暂无订单");
                        return;
                    }

                    // 默认显示最新订单
                    Order latestOrder = orders.get(0);
                    updateOrderInfo(latestOrder);

                    // 继续请求商品数据
                    loadOrderItems(latestOrder.getOrderId());

                } else {
                    showErrorState("订单加载失败");
                }
            }

            @Override
            public void onFailure(Call<ResponseMessage<List<Order>>> call, Throwable t) {
                if (isAdded()) {
                    showErrorState("网络错误：" + t.getMessage());
                }
            }
        });
    }

    // 加载订单商品
    private void loadOrderItems(String orderId) {
        apiService.getOrderItems(orderId).enqueue(new Callback<ResponseMessage<List<OrderItem>>>() {
            @Override
            public void onResponse(Call<ResponseMessage<List<OrderItem>>> call,
                                   Response<ResponseMessage<List<OrderItem>>> response) {

                if (!isAdded()) return;

                if (response.isSuccessful() && response.body() != null) {
                    List<OrderItem> items = response.body().getData();

                    if (items != null && !items.isEmpty()) {
                        displayOrderItems(items);
                    } else {
                        showErrorState("订单中没有商品");
                    }
                }
            }

            @Override
            public void onFailure(Call<ResponseMessage<List<OrderItem>>> call, Throwable t) {
                if (isAdded()) {
                    showErrorState("商品加载失败：" + t.getMessage());
                }
            }
        });
    }

    // 显示订单基本信息
    private void updateOrderInfo(Order order) {
        requireActivity().runOnUiThread(() -> {
            orderStatusText.setText(getStatusText(order.getStatus()));
            totalPriceText.setText(String.format("￥%.2f", order.getTotalAmount()));
            itemCountText.setText(String.format("共%d件商品", order.getItemCount()));

            // 保存当前订单ID（用于后续操作）
            String currentOrderId = order.getOrderId();
        });
    }

    // 显示订单商品
    private void displayOrderItems(List<OrderItem> items) {
        requireActivity().runOnUiThread(() -> {
            // 商品1
            if (items.size() > 0) {
                OrderItem item1 = items.get(0);
                Glide.with(this).load(item1.getImageUrl()).into(item1Image);
                item1Image.setOnClickListener(v -> showItemDetail(item1));
            }

            // 商品2（如果有）
            if (items.size() > 1) {
                OrderItem item2 = items.get(1);
                Glide.with(this).load(item2.getImageUrl()).into(item2Image);
                item2Image.setOnClickListener(v -> showItemDetail(item2));
            }
        });
    }

    private void showItemDetail(OrderItem item) {
        if (item == null || !isAdded()) {
            return;
        }

        // 1. 创建Bundle传递参数
        Bundle args = new Bundle();
        args.putString("itemId", item.getItemId());
        args.putString("itemName", item.getName());
        args.putDouble("itemPrice", item.getPrice());
        args.putString("itemImage", item.getImageUrl());
        args.putString("itemSpec", item.getSpec());
        args.putString("itemCode", item.getItemCode());

        // 2. 创建Fragment实例并设置参数
        OrderItem fragment = new OrderItem();
        fragment.setArguments(args);

        // 3. 执行Fragment跳转
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new OrderDetailFragment())
                .addToBackStack("item_detail")  // 添加到返回栈
                .commit();

    }

    // 状态码转文字
    private String getStatusText(int status) {
        switch (status) {
            case 1:
                return "待付款";
            case 2:
                return "待发货";
            case 3:
                return "待收货";
            case 4:
                return "已完成";
            case 5:
                return "已取消";
            default:
                return "未知状态";
        }
    }

    // 加载状态
    private void showLoadingState() {
        orderStatusText.setText("加载中...");
        totalPriceText.setText("--");
        itemCountText.setText("--");
    }

    // 空状态
    private void showEmptyState(String message) {
        orderStatusText.setText(message);
        totalPriceText.setText("--");
        itemCountText.setText("--");
    }

    // 错误状态
    private void showErrorState(String error) {
        orderStatusText.setText("加载失败");
        totalPriceText.setText("--");
        itemCountText.setText("--");
        showErrorState(error);
    }
}