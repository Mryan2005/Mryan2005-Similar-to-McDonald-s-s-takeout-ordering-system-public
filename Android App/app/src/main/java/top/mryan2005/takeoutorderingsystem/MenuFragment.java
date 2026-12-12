package top.mryan2005.takeoutorderingsystem;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import top.mryan2005.takeoutorderingsystem.Mods.ApiClient;
import top.mryan2005.takeoutorderingsystem.Mods.ApiService;
import top.mryan2005.takeoutorderingsystem.Mods.CartDetailBottomSheetFragment;
import top.mryan2005.takeoutorderingsystem.Mods.CartItem;
import top.mryan2005.takeoutorderingsystem.Mods.Combo;
import top.mryan2005.takeoutorderingsystem.Mods.JWT;
import top.mryan2005.takeoutorderingsystem.Mods.MenuItem;
import top.mryan2005.takeoutorderingsystem.Mods.Order;
import top.mryan2005.takeoutorderingsystem.Mods.OrderRequestDto;
import top.mryan2005.takeoutorderingsystem.Mods.Product;
import top.mryan2005.takeoutorderingsystem.Mods.ProductAdapter;
import top.mryan2005.takeoutorderingsystem.Mods.ProductDetailDialogFragment;
import top.mryan2005.takeoutorderingsystem.Mods.ResponseMessage;
import top.mryan2005.takeoutorderingsystem.util.CartManager;

public class MenuFragment extends Fragment implements ProductAdapter.ProductItemClickListener,
        CartDetailBottomSheetFragment.CartDetailListener {
    private final ApiService api = ApiClient.getClient().create(ApiService.class);
    private final CartManager cart = CartManager.getInstance();
    private final List<Call<?>> loading = new ArrayList<>();
    private final List<Combo> combos = new ArrayList<>();
    private final List<MenuItem> dishes = new ArrayList<>();
    private ProductAdapter adapter;
    private Button checkout;
    private ProgressBar progress;

    public MenuFragment() {
        super(R.layout.activity_menu_fragment);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        RecyclerView products = view.findViewById(R.id.recyclerViewProducts);
        products.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ProductAdapter(requireContext(), new ArrayList<>(), this);
        products.setAdapter(adapter);
        progress = view.findViewById(R.id.progressBarOrdering);
        checkout = view.findViewById(R.id.buttonCheckout);
        checkout.setOnClickListener(v -> handleCheckout());
        view.findViewById(R.id.layoutCartInfo).setOnClickListener(v -> showCart());

        View bar = view.findViewById(R.id.layoutCartBar);
        TextView total = view.findViewById(R.id.textViewTotalAmount);
        cart.getTotalAmountLiveData().observe(getViewLifecycleOwner(), amount ->
                total.setText(String.format(Locale.getDefault(), "总计: ¥%.2f", amount)));
        cart.getCartItemsLiveData().observe(getViewLifecycleOwner(), items -> {
            bar.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
            adapter.notifyDataSetChanged();
        });
        cart.checkingOut().observe(getViewLifecycleOwner(), busy -> updateProgress());
        fetch(api.getAllAvailableCombos(), combos, "套餐");
        fetch(api.getAllAvailableMenuItems(), dishes, "单品");
        updateProgress();
    }

    private void updateProgress() {
        boolean busy = Boolean.TRUE.equals(cart.checkingOut().getValue());
        checkout.setEnabled(!busy);
        progress.setVisibility(busy || !loading.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private <T extends Product> void fetch(Call<ResponseMessage<List<T>>> call, List<T> target, String label) {
        loading.add(call);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<ResponseMessage<List<T>>> call, Response<ResponseMessage<List<T>>> response) {
                ResponseMessage<List<T>> body = response.body();
                complete(response.isSuccessful() && body != null && body.getCode() == 200 ? body.getData() : null);
            }

            @Override
            public void onFailure(Call<ResponseMessage<List<T>>> call, Throwable error) {
                complete(null);
            }

            private void complete(@Nullable List<T> result) {
                if (!loading.remove(call)) return;
                if (result == null) message("获取" + label + "失败");
                else target.addAll(result);
                if (loading.isEmpty()) showProducts();
            }
        });
    }

    private void showProducts() {
        updateProgress();
        List<Object> rows = new ArrayList<>();
        if (!combos.isEmpty()) {
            rows.add("超值套餐");
            rows.addAll(combos);
        }
        if (!dishes.isEmpty()) {
            rows.add("美味单品");
            rows.addAll(dishes);
        }
        adapter.updateData(rows);
        if (rows.isEmpty()) message("暂无可点商品");
    }

    @Override
    public void onProductItemClicked(Product product) {
        if (product.getPrice() == null) {
            message("商品价格暂不可用");
            return;
        }
        ProductDetailDialogFragment.newInstance(product).show(getChildFragmentManager(), "ProductDetailDialog");
    }

    private void showCart() {
        CartDetailBottomSheetFragment sheet = CartDetailBottomSheetFragment.newInstance();
        sheet.show(getChildFragmentManager(), "CartDetailBottomSheet");
    }

    @Override
    public void onCheckoutClickedFromSheet() {
        handleCheckout();
    }

    private void handleCheckout() {
        if (getView() == null || !checkout.isEnabled()) return;
        if (!JWT.hasValidToken()) {
            ((MainActivity) requireActivity()).showLogin();
            return;
        }
        List<CartItem> submitted = cart.beginCheckout();
        if (submitted.isEmpty()) return;
        String token = JWT.getToken();
        api.createOrder("Bearer " + token, OrderRequestDto.fromCart(submitted)).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<ResponseMessage<Order>> call, Response<ResponseMessage<Order>> response) {
                ResponseMessage<Order> body = response.body();
                boolean success = response.isSuccessful() && body != null && body.getCode() == 200 && body.getData() != null;
                boolean sameSession = token.equals(JWT.getToken());
                cart.finishCheckout(submitted, success && sameSession);
                if (getView() == null || !sameSession) return;
                if (success) {
                    message("订单创建成功");
                    BottomNavigationView nav = requireActivity().findViewById(R.id.nav_rent_view);
                    nav.setSelectedItemId(R.id.nav_order);
                } else if (response.code() == 401) {
                    JWT.logout();
                    ((MainActivity) requireActivity()).showLogin();
                } else {
                    message("订单未创建，请检查商品是否已下架或核对订单列表");
                }
            }

            @Override
            public void onFailure(Call<ResponseMessage<Order>> call, Throwable error) {
                cart.finishCheckout(submitted, false);
                if (getView() != null && token.equals(JWT.getToken())) message("网络异常，请先核对订单列表");
            }
        });
    }

    private void message(String text) {
        Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        // 只取消读取请求，已提交的订单仍须等待服务端确认。
        for (Call<?> call : loading) call.cancel();
        loading.clear();
        dishes.clear();
        combos.clear();
        RecyclerView products = requireView().findViewById(R.id.recyclerViewProducts);
        products.setAdapter(null);
        adapter = null;
        checkout = null;
        progress = null;
        super.onDestroyView();
    }
}
