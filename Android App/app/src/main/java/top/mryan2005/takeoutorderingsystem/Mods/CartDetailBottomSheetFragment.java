package top.mryan2005.takeoutorderingsystem.Mods; // 或者你存放Fragment的包

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import top.mryan2005.takeoutorderingsystem.R;
import top.mryan2005.takeoutorderingsystem.util.CartManager;

public class CartDetailBottomSheetFragment extends BottomSheetDialogFragment {

    private static final String TAG = "CartDetailBottomSheet";

    private RecyclerView recyclerViewCartDetails;
    private CartDetailAdapter cartDetailAdapter;
    private TextView textViewTotalAmountSheet;
    private Button buttonClearCart; // 可选：清空购物车按钮
    private Button buttonCheckoutSheet; // 在Sheet中的结算按钮

    private CartManager cartManager;
    private List<CartItem> currentCartItems = new ArrayList<>();

    // 可选的回调接口，用于通知父Fragment结算等操作
    public interface CartDetailListener {
        void onCheckoutClickedFromSheet();
    }
    private CartDetailListener listener;

    public static CartDetailBottomSheetFragment newInstance() {
        return new CartDetailBottomSheetFragment();
    }

    public void setCartDetailListener(CartDetailListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        cartManager = CartManager.getInstance();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_cart_detail, container, false); // 下一步创建这个布局

        recyclerViewCartDetails = view.findViewById(R.id.recyclerViewCartDetails);
        textViewTotalAmountSheet = view.findViewById(R.id.textViewTotalAmountSheet);
        buttonClearCart = view.findViewById(R.id.buttonClearCart);
        buttonCheckoutSheet = view.findViewById(R.id.buttonCheckoutSheet);

        setupRecyclerView();
        setupClickListeners();

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        observeCartChanges();
    }

    private void setupRecyclerView() {
        cartDetailAdapter = new CartDetailAdapter(currentCartItems);
        recyclerViewCartDetails.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewCartDetails.setAdapter(cartDetailAdapter);
    }

    private void setupClickListeners() {
        buttonClearCart.setOnClickListener(v -> {
            cartManager.clearCart();
            // 清空后可以自动关闭，或者让用户手动关闭
            // dismiss(); // 如果希望清空后自动关闭
        });

        buttonCheckoutSheet.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCheckoutClickedFromSheet();
            }
            dismiss(); // 点击结算后关闭详情页
        });
    }

    private void observeCartChanges() {
        cartManager.getCartItemsLiveData().observe(getViewLifecycleOwner(), cartItems -> {
            if (cartItems != null) {
                currentCartItems = cartItems;
                cartDetailAdapter.updateCartItems(cartItems);
                if (cartItems.isEmpty()) {
                    dismiss(); // 如果购物车空了，自动关闭详情页
                }
            }
        });

        cartManager.getTotalAmountLiveData().observe(getViewLifecycleOwner(), totalAmount -> {
            if (totalAmount != null) {
                textViewTotalAmountSheet.setText(String.format(Locale.getDefault(), "总计: ¥%.2f", totalAmount));
                buttonCheckoutSheet.setEnabled(totalAmount > 0); // 购物车有东西才能结算
            } else {
                buttonCheckoutSheet.setEnabled(false);
            }
        });
    }
}