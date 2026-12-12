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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import top.mryan2005.takeoutorderingsystem.Mods.Order;
import top.mryan2005.takeoutorderingsystem.Mods.OrderItem;
import top.mryan2005.takeoutorderingsystem.R;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private Context context;
    private List<Order> orderList;
    private OnOrderItemClickListener listener;

    public interface OnOrderItemClickListener {
        void onInvoiceButtonClick(Order order);
        void onReorderButtonClick(Order order);
        void onOrderItemCardClick(Order order); // For clicking the whole card
    }

    public OrderAdapter(Context context, List<Order> orderList, OnOrderItemClickListener listener) {
        this.context = context;
        this.orderList = orderList != null ? orderList : new ArrayList<>();
        this.listener = listener;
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

        holder.orderStatusText.setText(currentOrder.getStatusLabel());
        holder.totalPriceText.setText(String.format(Locale.getDefault(), "￥%.2f", currentOrder.getTotalAmount()));
        holder.itemCountText.setText(String.format(Locale.getDefault(), "共%d件", currentOrder.getItemCount())); // "件" not "件商品" to fit better

        // Clear previous images and set visibility
        holder.item1Image.setImageDrawable(null); // Clear previous image
        holder.item1Image.setVisibility(View.GONE);
        holder.item2Image.setImageDrawable(null); // Clear previous image
        holder.item2Image.setVisibility(View.GONE);

        List<OrderItem> lines = currentOrder.getOrderItems();
        showImage(holder.item1Image, lines, 0);
        showImage(holder.item2Image, lines, 1);
        holder.invoiceButton.setText(currentOrder.canPay() ? "模拟支付" : "详情");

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

    private void showImage(ImageView view, List<OrderItem> items, int index) {
        Glide.with(view).clear(view);
        if (index >= items.size()) return;
        view.setVisibility(View.VISIBLE);
        String image = items.get(index).getImageUrl();
        Glide.with(view).load(image)
                .placeholder(R.drawable.app_logo).error(R.drawable.app_logo).into(view);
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