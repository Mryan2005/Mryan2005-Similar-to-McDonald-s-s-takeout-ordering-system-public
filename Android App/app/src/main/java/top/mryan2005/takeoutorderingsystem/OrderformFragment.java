package top.mryan2005.takeoutorderingsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class OrderformFragment extends Fragment {

    // 订单信息区域
    private TextView orderStatusText;
    private ImageView item1Image;
    private ImageView item2Image;
    private TextView totalPriceText;
    private TextView itemCountText;

    // 按钮区域
    private Button invoiceButton;
    private Button reorderButton;

    // 底部导航
    private int currentFragmentId = R.id.nav_home;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_order_form, container, false);

        initViews(view);
        setupClickListeners();
        loadOrderData();

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 找到这个LinearLayout
        LinearLayout orderCardLayout = view.findViewById(R.id.order_card_layout);
        // 注意：需要在XML中为这个LinearLayout添加android:id="@+id/order_card_layout"

        // 设置点击监听器
        orderCardLayout.setOnClickListener(v -> {
            // 创建跳转到OrderInquiryActivity的Intent
            loadFragment(new OrderDetailFragment());

        });
    }

    private void initViews(View rootView) {
        orderStatusText = rootView.findViewById(R.id.order_status);
        item1Image = rootView.findViewById(R.id.item1);
        item2Image = rootView.findViewById(R.id.item2);
        totalPriceText = rootView.findViewById(R.id.price);
        itemCountText = rootView.findViewById(R.id.item_count);
        invoiceButton = rootView.findViewById(R.id.invoice_button);
        reorderButton = rootView.findViewById(R.id.reorder_button);
    }

    private void setupClickListeners() {
        //invoiceButton.setOnClickListener(v -> {
            //Intent intent = new Intent(requireActivity(), InvoiceActivity.class);
            //startActivity(intent);
        //});

        reorderButton.setOnClickListener(v -> reorderItems());

        item1Image.setOnClickListener(v -> showItemDetail(1));
        item2Image.setOnClickListener(v -> showItemDetail(2));
    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
        fragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }

    private void loadOrderData() {
        orderStatusText.setText(requireContext().getString(R.string.order_success));
        totalPriceText.setText("￥13.9");
        itemCountText.setText("共2件");
    }

    private void reorderItems() {
        // 实现再来一单逻辑
    }

    private void showItemDetail(int itemId) {
        // 显示商品详情
    }
}