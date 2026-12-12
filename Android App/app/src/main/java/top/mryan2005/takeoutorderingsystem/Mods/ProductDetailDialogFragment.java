package top.mryan2005.takeoutorderingsystem.Mods;

import android.app.Dialog;
import android.os.Bundle;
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

    private static final String ARG_PRODUCT = "product";

    private ImageView imageViewProductDetail;
    private TextView textViewProductNameDetail;
    private TextView textViewProductDescriptionDetail;
    private ImageButton buttonRemoveItemDetail;
    private TextView textViewQuantityDetail;
    private ImageButton buttonAddItemDetail;
    private Button buttonAddToCartDetail;
    private ImageButton buttonCloseDialog;

    private CartManager cartManager;
    private Product currentProduct;
    private int currentQuantityInDialog;
    private int initialQuantity;

    public static ProductDetailDialogFragment newInstance(Product product) {
        ProductDetailDialogFragment fragment = new ProductDetailDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PRODUCT, product);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        cartManager = CartManager.getInstance();
        currentProduct = androidx.core.os.BundleCompat.getSerializable(requireArguments(), ARG_PRODUCT, Product.class);
        initialQuantity = cartManager.getQuantity(currentProduct);
        currentQuantityInDialog = initialQuantity;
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


        return dialog;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {

            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);

        }
    }

    private void populateProductDetails() {
        textViewProductNameDetail.setText(currentProduct.getName());
        textViewProductDescriptionDetail.setText(currentProduct.getDescription());
        Glide.with(this)
                .load(currentProduct.getImageUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_foreground)
                .into(imageViewProductDetail);
    }

    private void updateQuantityUI() {
        textViewQuantityDetail.setText(String.valueOf(currentQuantityInDialog));
        buttonRemoveItemDetail.setVisibility(currentQuantityInDialog > 0 ? View.VISIBLE : View.INVISIBLE);
        if (currentQuantityInDialog == 0 && initialQuantity > 0) {
            buttonAddToCartDetail.setText("移出购物车");
            return;
        }
        double subtotal = currentProduct.getPrice() * Math.max(1, currentQuantityInDialog);
        String label = initialQuantity == 0 ? "添加到购物车" : "更新购物车";
        buttonAddToCartDetail.setText(String.format(Locale.getDefault(), "%s ¥%.2f", label, subtotal));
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
            int quantity = initialQuantity == 0 ? Math.max(1, currentQuantityInDialog) : currentQuantityInDialog;
            cartManager.updateItemQuantity(currentProduct, quantity);
            dismiss();
        });
    }
}
