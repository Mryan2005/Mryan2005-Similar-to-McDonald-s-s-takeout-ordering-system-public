package top.mryan2005.takeoutorderingsystem.Mods; // 或者你存放Adapter的包

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;
import top.mryan2005.takeoutorderingsystem.R;

public class CartDetailAdapter extends RecyclerView.Adapter<CartDetailAdapter.ViewHolder> {

    private List<CartItem> cartItems;

    public CartDetailAdapter(List<CartItem> cartItems) {
        this.cartItems = cartItems;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart_detail, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        holder.textViewCartItemName.setText(item.getName());
        holder.textViewCartItemQuantity.setText(String.format(Locale.getDefault(), "x %d", item.getQuantity()));
        holder.textViewCartItemSubtotal.setText(String.format(Locale.getDefault(), "¥%.2f", item.getSubtotal()));
    }

    @Override
    public int getItemCount() {
        return cartItems == null ? 0 : cartItems.size();
    }

    public void updateCartItems(List<CartItem> newCartItems) {
        this.cartItems = newCartItems;
        notifyDataSetChanged(); // 可以优化为 DiffUtil
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewCartItemName;
        TextView textViewCartItemQuantity;
        TextView textViewCartItemSubtotal;

        ViewHolder(View itemView) {
            super(itemView);
            textViewCartItemName = itemView.findViewById(R.id.textViewCartItemName);
            textViewCartItemQuantity = itemView.findViewById(R.id.textViewCartItemQuantity);
            textViewCartItemSubtotal = itemView.findViewById(R.id.textViewCartItemSubtotal);
        }
    }
}