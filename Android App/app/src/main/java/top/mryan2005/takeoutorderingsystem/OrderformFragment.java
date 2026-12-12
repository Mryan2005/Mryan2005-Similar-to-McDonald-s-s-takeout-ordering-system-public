package top.mryan2005.takeoutorderingsystem;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar; // Added
import android.widget.TextView;    // Added for empty/error state
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager; // Added
import androidx.recyclerview.widget.RecyclerView;       // Added

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import top.mryan2005.takeoutorderingsystem.Mods.ApiClient;
import top.mryan2005.takeoutorderingsystem.Mods.ApiService;
import top.mryan2005.takeoutorderingsystem.Mods.JWT;
import top.mryan2005.takeoutorderingsystem.Mods.Order;
// OrderItem is not directly used here anymore for main list, but adapter uses it
import top.mryan2005.takeoutorderingsystem.Mods.ResponseMessage;
import top.mryan2005.takeoutorderingsystem.adapter.OrderAdapter; // Import your adapter

public class OrderformFragment extends Fragment implements OrderAdapter.OnOrderItemClickListener {

    private RecyclerView ordersRecyclerView;
    private OrderAdapter orderAdapter;
    private List<Order> orderList;

    private ProgressBar progressBar;
    private TextView emptyErrorTextView; // For showing empty or error messages

    private ApiService apiService;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_order_form, container, false);
        Log.d("OrderformFragment", "onCreateView called");
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize RecyclerView and other views
        ordersRecyclerView = view.findViewById(R.id.orders_recycler_view); // From activity_order_form.xml
        progressBar = view.findViewById(R.id.progress_bar);             // Add this to your layout
        emptyErrorTextView = view.findViewById(R.id.empty_or_error_text_view); // Add this

        apiService = ApiClient.getClient().create(ApiService.class);

        setupRecyclerView();
        loadUserOrders();
    }

    private void setupRecyclerView() {
        orderList = new ArrayList<>();
        orderAdapter = new OrderAdapter(requireContext(), orderList, this);
        ordersRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        ordersRecyclerView.setAdapter(orderAdapter);
    }

    private void loadUserOrders() {
        String uid = JWT.getUserId();
        if (!JWT.hasValidToken() || uid == null || uid.isEmpty()) {
            showErrorState("用户未登录"); // Use the new state method
            return;
        }

        showLoadingState(true);

        apiService.getUserOrders("Bearer " + top.mryan2005.takeoutorderingsystem.Mods.JWT.getToken(), uid).enqueue(new Callback<ResponseMessage<List<Order>>>() {
            @Override
            public void onResponse(Call<ResponseMessage<List<Order>>> call, Response<ResponseMessage<List<Order>>> response) {
                if (!isAdded() || getView() == null) return;
                if (response.code() == 401) {
                    ((MainActivity) requireActivity()).signOut();
                    return;
                }
                showLoadingState(false);

                if (response.isSuccessful() && response.body() != null) {
                    ResponseMessage<List<Order>> responseData = response.body();
                    // Assuming ResponseMessage has a way to check actual success (e.g., a status code or boolean flag)
                    // For now, let's assume if getData() is not null, it's a "business" success.
                    // You might need: if (responseData.isSuccess() && responseData.getData() != null)
                    List<Order> fetchedOrders = responseData.getData();
                    if (fetchedOrders != null && !fetchedOrders.isEmpty()) {
                        orderAdapter.setOrders(fetchedOrders);
                        showDataState();
                    } else {
                        orderAdapter.setOrders(new ArrayList<>()); // Clear list
                        showEmptyState("您还没有订单");
                    }
                } else {
                    orderAdapter.setOrders(new ArrayList<>());
                    showErrorState("订单加载失败 (Code: " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ResponseMessage<List<Order>>> call, Throwable t) {
                if (!isAdded() || getView() == null) return;
                showLoadingState(false);
                orderAdapter.setOrders(new ArrayList<>());
                showErrorState("网络错误：" + t.getMessage());
            }
        });
    }

    private void showLoadingState(boolean isLoading) {
        if (progressBar != null) progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        if (isLoading) {
            if (ordersRecyclerView != null) ordersRecyclerView.setVisibility(View.GONE);
            if (emptyErrorTextView != null) emptyErrorTextView.setVisibility(View.GONE);
        }
    }

    private void showDataState() {
        if (ordersRecyclerView != null) ordersRecyclerView.setVisibility(View.VISIBLE);
        if (emptyErrorTextView != null) emptyErrorTextView.setVisibility(View.GONE);
    }

    private void showEmptyState(String message) {
        if (ordersRecyclerView != null) ordersRecyclerView.setVisibility(View.GONE);
        if (emptyErrorTextView != null) {
            emptyErrorTextView.setText(message);
            emptyErrorTextView.setVisibility(View.VISIBLE);
        }
        Log.d("OrderformFragment", "Empty State: " + message);
    }

    private void showErrorState(String error) {
        if (ordersRecyclerView != null) ordersRecyclerView.setVisibility(View.GONE);
        if (emptyErrorTextView != null) {
            emptyErrorTextView.setText(error);
            emptyErrorTextView.setVisibility(View.VISIBLE);
        }
        Log.e("OrderformFragment", "Error State: " + error);
        Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onInvoiceButtonClick(Order order) {
        onOrderItemCardClick(order);
    }

    @Override
    public void onOrderItemCardClick(Order order) {
        StringBuilder lines = new StringBuilder();
        for (var line : order.getOrderItems()) {
            lines.append(line.getName() == null ? "商品 #" + line.getItemId() : line.getName())
                    .append(" × ").append(line.getQuantity())
                    .append(String.format(java.util.Locale.CHINA, "   ￥%.2f%n", line.getPrice() * line.getQuantity()));
        }
        lines.append(String.format(java.util.Locale.CHINA, "%n合计 ￥%.2f · %s", order.getTotalAmount(), order.getStatusLabel()));
        var dialog = new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("订单 #" + order.getOrderId()).setMessage(lines).setNegativeButton("关闭", null);
        if (order.canPay()) dialog.setPositiveButton("模拟支付", (d, w) -> submit(apiService.pay(
                "Bearer " + JWT.getToken(), java.util.Collections.singletonMap("orderId", Integer.valueOf(order.getOrderId())))));
        dialog.show();
    }

    @Override
    public void onReorderButtonClick(Order order) {
        var items = new ArrayList<top.mryan2005.takeoutorderingsystem.Mods.OrderItemDto>();
        for (var line : order.getOrderItems()) {
            if (line.getItemId() == null || line.getProductType() == null) {
                showErrorState("该订单缺少商品信息，请从菜单重新选择");
                return;
            }
            items.add(new top.mryan2005.takeoutorderingsystem.Mods.OrderItemDto(
                    Integer.valueOf(line.getItemId()), line.getProductType(), line.getQuantity(), null, null));
        }
        if (items.isEmpty()) return;
        var request = new top.mryan2005.takeoutorderingsystem.Mods.OrderRequestDto(null, null, items);
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("再来一单").setMessage("按当前菜单价格创建新的待付款订单？")
                .setNegativeButton("取消", null).setPositiveButton("确认", (d, w) ->
                        submit(apiService.createOrder("Bearer " + JWT.getToken(), request))).show();
    }

    private boolean submitting;

    private <T> void submit(Call<ResponseMessage<T>> call) {
        if (submitting) return;
        submitting = true;
        call.enqueue(new Callback<ResponseMessage<T>>() {
            @Override
            public void onResponse(Call<ResponseMessage<T>> request, Response<ResponseMessage<T>> response) {
                submitting = false;
                if (!isAdded() || getView() == null) return;
                boolean ok = response.isSuccessful() && response.body() != null && response.body().getCode() == 200;
                Toast.makeText(requireContext(), ok ? "操作成功" : "操作未完成，请核对订单或商品状态", Toast.LENGTH_SHORT).show();
                loadUserOrders();
            }

            @Override
            public void onFailure(Call<ResponseMessage<T>> request, Throwable error) {
                submitting = false;
                if (isAdded()) Toast.makeText(requireContext(), "网络异常，请核对订单状态", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
