package top.mryan2005.takeoutorderingsystem.Mods; // 或者你存放Adapter的包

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
import top.mryan2005.takeoutorderingsystem.R; // 确保R文件被正确导入
import top.mryan2005.takeoutorderingsystem.util.CartManager; // 引入CartManager

public class ProductAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_PRODUCT = 1;

    private Context context;
    private List<Object> displayItems; // 包含 String (Header) 或 MenuItem/Combo (Product)
    private ProductItemClickListener itemClickListener;
    private CartManager cartManager;

    public interface ProductItemClickListener {
        void onProductItemClicked(Object product, String productType); // product是MenuItem或Combo
    }

    public ProductAdapter(Context context, List<Object> displayItems, ProductItemClickListener itemClickListener) {
        this.context = context;
        this.displayItems = displayItems;
        this.itemClickListener = itemClickListener;
        this.cartManager = CartManager.getInstance(); // 获取CartManager实例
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
        } else { // VIEW_TYPE_PRODUCT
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
        } else { // VIEW_TYPE_PRODUCT
            ProductViewHolder productHolder = (ProductViewHolder) holder;
            Object product = item; // MenuItem 或 Combo
            String productType;
            String name;
            Double price;
            String imageUrl;
            String description; // 为详情页准备

            if (product instanceof MenuItem) {
                productType = "single";
                MenuItem menuItem = (MenuItem) product;
                name = menuItem.getName();
                price = menuItem.getPrice();
                imageUrl = menuItem.getImageUrl();
                description = menuItem.getDescription();
            } else if (product instanceof Combo) {
                productType = "combo";
                Combo comboItem = (Combo) product;
                name = comboItem.getName();
                price = comboItem.getPrice();
                imageUrl = comboItem.getImageUrl();
                description = comboItem.getDescription();
            } else {
                return; // 不支持的类型
            }

            productHolder.textViewProductName.setText(name);
            if (price != null) {
                productHolder.textViewProductPrice.setText(String.format(Locale.getDefault(), "¥%.2f", price));
            } else {
                productHolder.textViewProductPrice.setText("¥N/A");
            }

            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_launcher_background) // 替换为你的占位图
                    .error(R.drawable.ic_launcher_foreground)       // 替换为你的错误图
                    .into(productHolder.imageViewProduct);

            // 从CartManager获取数量并更新UI
            int quantity = cartManager.getQuantity(product, productType);
            if (quantity > 0) {
                productHolder.textViewQuantity.setText(String.valueOf(quantity));
                productHolder.textViewQuantity.setVisibility(View.VISIBLE);
                productHolder.buttonRemoveItem.setVisibility(View.VISIBLE);
            } else {
                productHolder.textViewQuantity.setVisibility(View.GONE);
                productHolder.buttonRemoveItem.setVisibility(View.GONE);
            }

            // 添加按钮点击事件
            productHolder.buttonAddItem.setOnClickListener(v -> {
                cartManager.addItem(product, productType);
                int newQuantity = cartManager.getQuantity(product, productType);
                productHolder.textViewQuantity.setText(String.valueOf(newQuantity));
                productHolder.textViewQuantity.setVisibility(View.VISIBLE);
                productHolder.buttonRemoveItem.setVisibility(View.VISIBLE);
                // 注意: CartManager的LiveData会通知Fragment更新总价等，这里只更新当前项UI
            });

            // 减少按钮点击事件
            productHolder.buttonRemoveItem.setOnClickListener(v -> {
                cartManager.removeItem(product, productType);
                int newQuantity = cartManager.getQuantity(product, productType);
                if (newQuantity > 0) {
                    productHolder.textViewQuantity.setText(String.valueOf(newQuantity));
                } else {
                    productHolder.textViewQuantity.setVisibility(View.GONE);
                    productHolder.buttonRemoveItem.setVisibility(View.GONE);
                }
            });

            // 整个列表项的点击事件 (用于进入详情页)
            productHolder.itemView.setOnClickListener(v -> {
                if (itemClickListener != null) {
                    itemClickListener.onProductItemClicked(product, productType);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return displayItems == null ? 0 : displayItems.size();
    }

    // ViewHolder for Product item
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

    // ViewHolder for Header item
    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView textViewSectionHeader;

        HeaderViewHolder(View itemView) {
            super(itemView);
            textViewSectionHeader = itemView.findViewById(R.id.textViewSectionHeader);
        }
    }

    // 用于Fragment更新数据后刷新列表
    public void updateData(List<Object> newDisplayItems) {
        this.displayItems.clear();
        this.displayItems.addAll(newDisplayItems);
        notifyDataSetChanged(); // 可以优化为 DiffUtil
    }
}