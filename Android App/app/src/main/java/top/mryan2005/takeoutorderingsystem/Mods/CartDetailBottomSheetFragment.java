package top.mryan2005.takeoutorderingsystem.Mods;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import java.util.Collections;
import java.util.Locale;
import top.mryan2005.takeoutorderingsystem.R;
import top.mryan2005.takeoutorderingsystem.util.CartManager;

public class CartDetailBottomSheetFragment extends BottomSheetDialogFragment {

    public interface CartDetailListener {
        void onCheckoutClickedFromSheet();
    }

    public CartDetailBottomSheetFragment() {
        super(R.layout.bottom_sheet_cart_detail);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        CartManager cart = CartManager.getInstance();
        RecyclerView list = view.findViewById(R.id.recyclerViewCartDetails);
        CartDetailAdapter adapter = new CartDetailAdapter(Collections.emptyList());
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);
        TextView total = view.findViewById(R.id.textViewTotalAmountSheet);
        Button checkout = view.findViewById(R.id.buttonCheckoutSheet);
        view.findViewById(R.id.buttonClearCart).setOnClickListener(v -> cart.clearCart());
        checkout.setOnClickListener(v -> {
            if (getParentFragment() instanceof CartDetailListener listener) listener.onCheckoutClickedFromSheet();
            dismiss();
        });
        cart.state().observe(getViewLifecycleOwner(), state -> {
            if (state.items().isEmpty()) {
                dismiss();
                return;
            }
            adapter.updateCartItems(state.items());
            total.setText(String.format(Locale.getDefault(), "总计: ¥%.2f", state.total()));
            checkout.setEnabled(state.canCheckout());
        });
    }
}
