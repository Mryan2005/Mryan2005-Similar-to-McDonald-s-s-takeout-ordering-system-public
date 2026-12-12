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
        if (uid == null || uid.isEmpty()) {
            showErrorState("用户未登录"); // Use the new state method
            return;
        }

        showLoadingState(true);

        apiService.getUserOrders("Bearer " + top.mryan2005.takeoutorderingsystem.Mods.JWT.getToken(), uid).enqueue(new Callback<ResponseMessage<List<Order>>>() {
            @Override
            public void onResponse(Call<ResponseMessage<List<Order>>> call, Response<ResponseMessage<List<Order>>> response) {
                if (!isAdded()) return;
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
                if (!isAdded()) return;
                showLoadingState(false);
                orderAdapter.setOrders(new ArrayList<>());
                showErrorState("网络错误：" + t.getMessage());
            }
        });
    }


    // Methods like loadOrderItems, updateOrderInfo, displayOrderItems are no longer needed directly in fragment
    // for the list display, as their logic is now in OrderAdapter.
    // showItemDetail can be called from onOrderItemCardClick if you want to navigate.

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

    // --- OrderAdapter.OnOrderItemClickListener Implementation ---
    @Override
    public void onInvoiceButtonClick(Order order) {
        Toast.makeText(requireContext(), "开发票 for order: " + order.getOrderId(), Toast.LENGTH_SHORT).show();
        // Intent intent = new Intent(requireActivity(), InvoiceActivity.class);
        // intent.putExtra("ORDER_ID", order.getOrderId());
        // startActivity(intent);
    }

    @Override
    public void onReorderButtonClick(Order order) {
        Toast.makeText(requireContext(), "再来一单 for order: " + order.getOrderId(), Toast.LENGTH_SHORT).show();
        // Implement reorder logic
    }

    @Override
    public void onOrderItemCardClick(Order order) {
        Toast.makeText(requireContext(), "Clicked order: " + order.getOrderId(), Toast.LENGTH_SHORT).show();
        // Navigate to OrderDetailFragment, passing order.getOrderId() or the whole Order object
        // Example:
        // OrderDetailFragment detailFragment = OrderDetailFragment.newInstance(order.getOrderId());
        // requireActivity().getSupportFragmentManager().beginTransaction()
        //        .replace(R.id.fragment_container, detailFragment) //  R.id.fragment_container is your main container
        //        .addToBackStack(null)
        //        .commit();
    }

    // The old showItemDetail is for OrderItem, which is different from an Order.
    // If clicking an order card goes to an OrderDetailFragment, that fragment would then
    // potentially call apiService.getOrderItems(orderId) to get all items for that specific order.
}