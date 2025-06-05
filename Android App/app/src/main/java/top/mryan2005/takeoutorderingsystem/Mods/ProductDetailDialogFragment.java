package top.mryan2005.takeoutorderingsystem.Mods; // 或者你存放Fragment的包

import android.app.Dialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.bumptech.glide.Glide;
import java.util.Locale;
import top.mryan2005.takeoutorderingsystem.R;
import top.mryan2005.takeoutorderingsystem.util.CartManager;

public class ProductDetailDialogFragment extends DialogFragment {

    private static final String TAG = "ProductDetailDialog";
    private static final String ARG_PRODUCT_ID = "product_id";
    private static final String ARG_PRODUCT_TYPE = "product_type";
    // 为了方便，我们直接传递对象，但要注意对象大小和序列化问题。
    // 对于简单对象，这通常没问题。如果对象复杂，只传ID，然后重新获取或从缓存获取。
    private static final String ARG_PRODUCT_OBJECT_MENU_ITEM = "product_object_menu_item";
    private static final String ARG_PRODUCT_OBJECT_COMBO = "product_object_combo";


    private ImageView imageViewProductDetail;
    private TextView textViewProductNameDetail;
    private TextView textViewProductDescriptionDetail;
    private ImageButton buttonRemoveItemDetail;
    private TextView textViewQuantityDetail;
    private ImageButton buttonAddItemDetail;
    private Button buttonAddToCartDetail;
    private ImageButton buttonCloseDialog;

    private CartManager cartManager;
    private Object currentProduct; // MenuItem 或 Combo
    private String currentProductType;
    private int currentQuantityInDialog = 0; // 弹窗内的数量状态
    private double currentPrice = 0.0;

    // 工厂方法来创建实例并传递参数
    public static ProductDetailDialogFragment newInstance(MenuItem menuItem) {
        ProductDetailDialogFragment fragment = new ProductDetailDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_PRODUCT_ID, menuItem.getId());
        args.putString(ARG_PRODUCT_TYPE, "single");
        // 传递整个对象 (需要MenuItem实现Parcelable或Serializable，或者用Gson转Json字符串)
        // 为了简单起见，我们暂时不实现Parcelable，直接在下面获取属性
        // 更好的做法是让MenuItem和Combo实现Parcelable
        args.putSerializable(ARG_PRODUCT_OBJECT_MENU_ITEM, menuItem); // MenuItem需要实现Serializable
        fragment.setArguments(args);
        return fragment;
    }

    public static ProductDetailDialogFragment newInstance(Combo comboItem) {
        ProductDetailDialogFragment fragment = new ProductDetailDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_PRODUCT_ID, comboItem.getId());
        args.putString(ARG_PRODUCT_TYPE, "combo");
        args.putSerializable(ARG_PRODUCT_OBJECT_COMBO, comboItem); // Combo需要实现Serializable
        fragment.setArguments(args);
        return fragment;
    }


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        cartManager = CartManager.getInstance();
        if (getArguments() != null) {
            currentProductType = getArguments().getString(ARG_PRODUCT_TYPE);
            if ("single".equals(currentProductType)) {
                // 如果 MenuItem 实现了 Serializable
                currentProduct = (MenuItem) getArguments().getSerializable(ARG_PRODUCT_OBJECT_MENU_ITEM);
                if (currentProduct != null) currentPrice = ((MenuItem)currentProduct).getPrice();
            } else if ("combo".equals(currentProductType)) {
                currentProduct = (Combo) getArguments().getSerializable(ARG_PRODUCT_OBJECT_COMBO);
                if (currentProduct != null) currentPrice = ((Combo)currentProduct).getPrice();
            }
        }
        if (currentProduct == null) {
            Log.e(TAG, "Product object is null, cannot proceed.");
            dismiss(); // 如果没有产品信息，关闭对话框
            return;
        }
        // 初始化弹窗内的数量为购物车中的数量
        currentQuantityInDialog = cartManager.getQuantity(currentProduct, currentProductType);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_product_detail, container, false);

        imageViewProductDetail = view.findViewById(R.id.imageViewProductDetail);
        textViewProductNameDetail = view.findViewById(R.id.textViewProductNameDetail);
        textViewProductDescriptionDetail = view.findViewById(R.id.textViewProductDescriptionDetail);
        buttonRemoveItemDetail = view.findViewById(R.id.buttonRemoveItemDetail);
        textViewQuantityDetail = view.findViewById(R.id.textViewQuantityDetail);
        buttonAddItemDetail = view.findViewById(R.id.buttonAddItemDetail);
        buttonAddToCartDetail = view.findViewById(R.id.buttonAddToCartDetail);
        buttonCloseDialog = view.findViewById(R.id.buttonCloseDialog);

        populateProductDetails();
        updateQuantityUI();
        setupClickListeners();

        return view;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        // 请求一个没有标题的窗口特性（可选，如果你想自定义整个对话框）
        // dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        return dialog;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            // 设置对话框宽度为屏幕宽度的某个比例，高度自适应
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            // dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent); // 如果有自定义圆角背景
        }
    }

    private void populateProductDetails() {
        if (currentProduct == null) return;

        String name = "", description = "", imageUrl = "";

        if (currentProduct instanceof MenuItem) {
            MenuItem item = (MenuItem) currentProduct;
            name = item.getName();
            description = item.getDescription();
            imageUrl = item.getImageUrl();
        } else if (currentProduct instanceof Combo) {
            Combo item = (Combo) currentProduct;
            name = item.getName();
            description = item.getDescription();
            imageUrl = item.getImageUrl();
        }

        textViewProductNameDetail.setText(name);
        textViewProductDescriptionDetail.setText(description);
        Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_launcher_background) // 替换
                .error(R.drawable.ic_launcher_foreground)       // 替换
                .into(imageViewProductDetail);
    }

    private void updateQuantityUI() {
        textViewQuantityDetail.setText(String.valueOf(currentQuantityInDialog));
        buttonRemoveItemDetail.setVisibility(currentQuantityInDialog > 0 ? View.VISIBLE : View.INVISIBLE); // 用INVISIBLE保持占位
        // 更新添加到购物车按钮的文本和状态
        if (currentQuantityInDialog > 0) {
            double subtotal = currentPrice * currentQuantityInDialog;
            buttonAddToCartDetail.setText(String.format(Locale.getDefault(), "更新购物车 ¥%.2f", subtotal));
        } else {
            buttonAddToCartDetail.setText(String.format(Locale.getDefault(), "添加到购物车 ¥%.2f", currentPrice));
        }
    }

    private void setupClickListeners() {
        buttonCloseDialog.setOnClickListener(v -> dismiss());

        buttonAddItemDetail.setOnClickListener(v -> {
            currentQuantityInDialog++;
            updateQuantityUI();
        });

        buttonRemoveItemDetail.setOnClickListener(v -> {
            if (currentQuantityInDialog > 0) {
                currentQuantityInDialog--;
                updateQuantityUI();
            }
        });

        buttonAddToCartDetail.setOnClickListener(v -> {
            // 将弹窗中的数量同步到CartManager
            cartManager.updateItemQuantity(currentProduct, currentProductType, currentQuantityInDialog);
            dismiss(); // 关闭弹窗
        });
    }
}