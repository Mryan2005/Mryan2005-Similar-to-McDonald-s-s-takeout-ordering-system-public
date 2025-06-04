package top.mryan2005.takeoutorderingsystem.Mods;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import top.mryan2005.takeoutorderingsystem.R;

public class DiscountsAdapter extends RecyclerView.Adapter<DiscountsAdapter.ViewHolder> {

    private List<Discount> discounts;

    public DiscountsAdapter(List<Discount> discounts) {
        this.discounts = discounts;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_discount, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Discount discount = discounts.get(position);
        holder.textViewDiscountName.setText(discount.getName());
        holder.textViewDiscountDescription.setText(discount.getDescription());
    }

    @Override
    public int getItemCount() {
        return discounts == null ? 0 : discounts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewDiscountName;
        TextView textViewDiscountDescription;

        ViewHolder(View itemView) {
            super(itemView);
            textViewDiscountName = itemView.findViewById(R.id.textViewDiscountName);
            textViewDiscountDescription = itemView.findViewById(R.id.textViewDiscountDescription);
        }
    }
}