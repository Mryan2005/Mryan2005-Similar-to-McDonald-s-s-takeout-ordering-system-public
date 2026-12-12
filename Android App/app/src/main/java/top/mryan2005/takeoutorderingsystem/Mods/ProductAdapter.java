package top.mryan2005.takeoutorderingsystem.Mods;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import java.util.Locale;
import top.mryan2005.takeoutorderingsystem.R;
import top.mryan2005.takeoutorderingsystem.util.CartManager;

public class ProductAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_PRODUCT = 1;

    private final Context context;
    private final List<Object> displayItems;
    private final ProductItemClickListener itemClickListener;
    private final CartManager cartManager;

    public interface ProductItemClickListener {
        void onProductItemClicked(Product product);
    }

    public ProductAdapter(Context context, List<Object> displayItems, ProductItemClickListener itemClickListener) {
        this.context = context;
        this.displayItems = displayItems;
        this.itemClickListener = itemClickListener;
        this.cartManager = CartManager.getInstance();
    }

    @Override
    public int getItemViewType(int position) {
        if (displayItems.get(position) instanceof String) {
            return VIEW_TYPE_HEADER;
        } else {
            return VIEW_TYPE_PRODUCT;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_HEADER) {
            View view = inflater.inflate(R.layout.item_section_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_product, parent, false);
            return new ProductViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = displayItems.get(position);
        if (holder.getItemViewType() == VIEW_TYPE_HEADER) {
            HeaderViewHolder headerHolder = (HeaderViewHolder) holder;
            headerHolder.textViewSectionHeader.setText((String) item);
        } else {
            ProductViewHolder productHolder = (ProductViewHolder) holder;
            Product product = (Product) item;
            productHolder.textViewProductName.setText(product.getName());
            Double price = product.getPrice();
            if (price != null) {
                productHolder.textViewProductPrice.setText(String.format(Locale.getDefault(), "¥%.2f", price));
            } else {
                productHolder.textViewProductPrice.setText("¥N/A");
            }

            Glide.with(context)
                    .load(product.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(productHolder.imageViewProduct);

            int quantity = cartManager.getQuantity(product);
            productHolder.textViewQuantity.setText(String.valueOf(quantity));
            productHolder.textViewQuantity.setVisibility(quantity > 0 ? View.VISIBLE : View.GONE);
            productHolder.buttonRemoveItem.setVisibility(quantity > 0 ? View.VISIBLE : View.GONE);
            productHolder.buttonAddItem.setEnabled(price != null);
            productHolder.buttonAddItem.setOnClickListener(v -> changeQuantity(product, 1));
            productHolder.buttonRemoveItem.setOnClickListener(v -> changeQuantity(product, -1));
            productHolder.itemView.setOnClickListener(v -> itemClickListener.onProductItemClicked(product));
        }
    }

    private void changeQuantity(Product product, int delta) {
        cartManager.updateItemQuantity(product, cartManager.getQuantity(product) + delta);
    }

    @Override
    public int getItemCount() {
        return displayItems == null ? 0 : displayItems.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewProduct;
        TextView textViewProductName;
        TextView textViewProductPrice;
        ImageButton buttonRemoveItem;
        TextView textViewQuantity;
        ImageButton buttonAddItem;

        ProductViewHolder(View itemView) {
            super(itemView);
            imageViewProduct = itemView.findViewById(R.id.imageViewProduct);
            textViewProductName = itemView.findViewById(R.id.textViewProductName);
            textViewProductPrice = itemView.findViewById(R.id.textViewProductPrice);
            buttonRemoveItem = itemView.findViewById(R.id.buttonRemoveItem);
            textViewQuantity = itemView.findViewById(R.id.textViewQuantity);
            buttonAddItem = itemView.findViewById(R.id.buttonAddItem);
        }
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView textViewSectionHeader;

        HeaderViewHolder(View itemView) {
            super(itemView);
            textViewSectionHeader = itemView.findViewById(R.id.textViewSectionHeader);
        }
    }

    public void updateData(List<Object> newDisplayItems) {
        this.displayItems.clear();
        this.displayItems.addAll(newDisplayItems);
        notifyDataSetChanged();
    }
}
