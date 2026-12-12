package top.mryan2005.takeoutorderingsystem.adapter; // Or your preferred adapter package

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast; // For example clicks

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import top.mryan2005.takeoutorderingsystem.Mods.ApiClient;
import top.mryan2005.takeoutorderingsystem.Mods.ApiService;
import top.mryan2005.takeoutorderingsystem.Mods.Order;
import top.mryan2005.takeoutorderingsystem.Mods.OrderItem;
import top.mryan2005.takeoutorderingsystem.Mods.ResponseMessage;
import top.mryan2005.takeoutorderingsystem.R;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private Context context;
    private List<Order> orderList;
    private OnOrderItemClickListener listener;
    private ApiService apiService; // For fetching order items per card

    public interface OnOrderItemClickListener {
        void onInvoiceButtonClick(Order order);
        void onReorderButtonClick(Order order);
        void onOrderItemCardClick(Order order); // For clicking the whole card
    }

    public OrderAdapter(Context context, List<Order> orderList, OnOrderItemClickListener listener) {
        this.context = context;
        this.orderList = orderList != null ? orderList : new ArrayList<>();
        this.listener = listener;
        this.apiService = ApiClient.getClient().create(ApiService.class); // Initialize here
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_card, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order currentOrder = orderList.get(position);

        holder.orderStatusText.setText(currentOrder.getStatus());
        holder.totalPriceText.setText(String.format(Locale.getDefault(), "￥%.2f", currentOrder.getTotalAmount()));
        holder.itemCountText.setText(String.format(Locale.getDefault(), "共%d件", currentOrder.getItemCount())); // "件" not "件商品" to fit better

        // Clear previous images and set visibility
        holder.item1Image.setImageDrawable(null); // Clear previous image
        holder.item1Image.setVisibility(View.GONE);
        holder.item2Image.setImageDrawable(null); // Clear previous image
        holder.item2Image.setVisibility(View.GONE);

        // Fetch and display order item images
        // Note: This makes an API call for each item. If 'Order' could contain preview image URLs, it'd be more efficient.
        loadOrderItemsForCard(currentOrder.getOrderId(), holder);


        holder.invoiceButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onInvoiceButtonClick(currentOrder);
            }
        });

        holder.reorderButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReorderButtonClick(currentOrder);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOrderItemCardClick(currentOrder);
            }
        });
    }

    private void loadOrderItemsForCard(String orderId, OrderViewHolder holder) {
        apiService.getOrderItems("Bearer " + top.mryan2005.takeoutorderingsystem.Mods.JWT.getToken(), orderId).enqueue(new Callback<ResponseMessage<List<OrderItem>>>() {
            @Override
            public void onResponse(Call<ResponseMessage<List<OrderItem>>> call, Response<ResponseMessage<List<OrderItem>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    try {
                        Object data = response.body().getData();
                        List<OrderItem> items;
                        if (data instanceof String) {
                            items = new Gson().fromJson((String) data, new TypeToken<List<OrderItem>>() {}.getType());
                        } else if (data instanceof List) {
                            // This part needs careful handling if the list isn't directly List<OrderItem>
                            // For now, assuming it can be cast or GSON can handle it if it's a list of maps
                            try {
                                items = (List<OrderItem>) data; // This might fail if it's List<Map>
                            } catch (ClassCastException e) {
                                // Fallback if it's a list of linkedtreemaps, try to convert via JSON
                                String jsonData = new Gson().toJson(data);
                                items = new Gson().fromJson(jsonData, new TypeToken<List<OrderItem>>() {}.getType());
                            }
                        } else {
                            Log.e("OrderAdapter", "Order items data format error for orderId: " + orderId);
                            return;
                        }

                        if (items != null && !items.isEmpty()) {
                            if (context == null) return; // Context might be null if fragment is detached

                            if (items.size() > 0) {
                                holder.item1Image.setVisibility(View.VISIBLE);
                                Glide.with(context).load(items.get(0).getImageUrl()).placeholder(R.drawable.app_logo) // Add a placeholder
                                        .error(R.drawable.app_logo) // Add an error image
                                        .into(holder.item1Image);
                            }
                            if (items.size() > 1) {
                                holder.item2Image.setVisibility(View.VISIBLE);
                                Glide.with(context).load(items.get(1).getImageUrl()).placeholder(R.drawable.app_logo)
                                        .error(R.drawable.app_logo)
                                        .into(holder.item2Image);
                            }
                        }
                    } catch (Exception e) {
                        Log.e("OrderAdapter", "Error parsing order items for orderId: " + orderId, e);
                    }
                } else {
                    Log.e("OrderAdapter", "Failed to load items for orderId: " + orderId + " Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ResponseMessage<List<OrderItem>>> call, Throwable t) {
                Log.e("OrderAdapter", "API failure loading items for orderId: " + orderId, t);
            }
        });
    }


    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public void setOrders(List<Order> newOrders) {
        this.orderList.clear();
        if (newOrders != null) {
            this.orderList.addAll(newOrders);
        }
        notifyDataSetChanged(); // Consider using DiffUtil for better performance
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView orderStatusText;
        ImageView item1Image;
        ImageView item2Image;
        TextView totalPriceText;
        TextView itemCountText;
        Button invoiceButton;
        Button reorderButton;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            // Note: The IDs in item_order_card.xml were item1_image, item2_image
            // Your fragment used item1, item2. Ensure consistency. I'll use item_order_card.xml IDs.
            orderStatusText = itemView.findViewById(R.id.order_status);
            item1Image = itemView.findViewById(R.id.item1_image); // From item_order_card.xml
            item2Image = itemView.findViewById(R.id.item2_image); // From item_order_card.xml
            totalPriceText = itemView.findViewById(R.id.price);
            itemCountText = itemView.findViewById(R.id.item_count);
            invoiceButton = itemView.findViewById(R.id.invoice_button);
            reorderButton = itemView.findViewById(R.id.reorder_button);
        }
    }
}