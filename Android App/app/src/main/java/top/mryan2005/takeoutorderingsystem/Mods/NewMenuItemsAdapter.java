package top.mryan2005.takeoutorderingsystem.Mods;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import top.mryan2005.takeoutorderingsystem.R;
import android.util.Log;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import android.graphics.drawable.Drawable; // 需要这个 import

public class NewMenuItemsAdapter extends RecyclerView.Adapter<NewMenuItemsAdapter.ViewHolder> {

    private static final String ADAPTER_TAG = "NewMenuItemsAdapter";
    private List<MenuItem> menuItems;
    private Context context;

    public NewMenuItemsAdapter(Context context, List<MenuItem> menuItems) {
        this.context = context;
        this.menuItems = menuItems;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carousel_menu, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MenuItem item = menuItems.get(position);
        holder.textViewMenuItemName.setText(item.getName());

        String imageUrl = item.getImageUrl();
        Log.d(ADAPTER_TAG, "Attempting to load image for item: " + item.getName() + ", URL: " + imageUrl);

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_launcher_background) // 你的占位图
                    .error(R.drawable.ic_launcher_foreground)       // 你的错误图
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                            Log.e(ADAPTER_TAG, "Glide onLoadFailed for URL: " + model, e);
                            if (e != null) {
                                for (Throwable t : e.getRootCauses()) {
                                    Log.e(ADAPTER_TAG, "Root cause: ", t);
                                }
                                e.logRootCauses(ADAPTER_TAG); // Glide 自己的日志方法
                            }
                            return false; //  返回 false 以便 Glide 继续调用 .error() 中设置的错误占位符
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                            Log.d(ADAPTER_TAG, "Glide onResourceReady for URL: " + model);
                            return false; // 返回 false 以便 Glide 将图片设置到 Target (ImageView)
                        }
                    })
                    .into(holder.imageViewMenuItem);
        } else {
            Log.w(ADAPTER_TAG, "Image URL is null or empty for item: " + item.getName());
            holder.imageViewMenuItem.setImageResource(R.drawable.ic_launcher_foreground);
        }
    }

    @Override
    public int getItemCount() {
        return menuItems == null ? 0 : menuItems.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewMenuItem;
        TextView textViewMenuItemName;

        ViewHolder(View itemView) {
            super(itemView);
            imageViewMenuItem = itemView.findViewById(R.id.imageViewMenuItem);
            textViewMenuItemName = itemView.findViewById(R.id.textViewMenuItemName);
        }
    }
}