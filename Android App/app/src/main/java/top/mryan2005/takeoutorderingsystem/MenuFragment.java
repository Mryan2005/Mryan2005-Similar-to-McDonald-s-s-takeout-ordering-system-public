package top.mryan2005.takeoutorderingsystem;

import android.graphics.Color; // 临时调试用
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException; // 用于读取 errorBody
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
import top.mryan2005.takeoutorderingsystem.Mods.OrderItemDto;
import top.mryan2005.takeoutorderingsystem.Mods.OrderRequestDto;
import top.mryan2005.takeoutorderingsystem.Mods.ProductAdapter;
import top.mryan2005.takeoutorderingsystem.Mods.ProductDetailDialogFragment;
import top.mryan2005.takeoutorderingsystem.Mods.ResponseMessage;
import top.mryan2005.takeoutorderingsystem.util.CartManager;

public class MenuFragment extends Fragment implements ProductAdapter.ProductItemClickListener, CartDetailBottomSheetFragment.CartDetailListener{

    private static final String TAG = "MenuFragment"; // 确保TAG正确

    private RecyclerView recyclerViewProducts;
    private ProductAdapter productAdapter;
    private List<Object> displayList = new ArrayList<>();

    private ApiService apiService;
    private CartManager cartManager;

    private LinearLayout layoutCartBar;
    private LinearLayout layoutCartInfo;
    private TextView textViewTotalAmount;
    private TextView textViewCartExpand;
    private Button buttonCheckout;
    private ProgressBar progressBarOrdering;

    private List<Combo> combosList = new ArrayList<>();
    private List<MenuItem> menuItemsList = new ArrayList<>();
    private final int[] pendingRequests = {2}; // 移到成员变量，确保在回调中是同一个实例


    public MenuFragment() {
        // Required empty public constructor
        Log.d(TAG, "Constructor called");
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate called");
        apiService = ApiClient.getClient().create(ApiService.class);
        cartManager = CartManager.getInstance();
        // 重置 pendingRequests 计数器，以防 Fragment 重用时出现问题
        pendingRequests[0] = 2;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView START");
        View view = inflater.inflate(R.layout.activity_menu_fragment, container, false);
        // view.setBackgroundColor(Color.CYAN); // 临时测试：看Fragment视图是否真的显示了

        recyclerViewProducts = view.findViewById(R.id.recyclerViewProducts);
        recyclerViewProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        // 在初始化Adapter时，确保displayList是新的实例或已清空
        displayList = new ArrayList<>();
        productAdapter = new ProductAdapter(getContext(), displayList, this);
        recyclerViewProducts.setAdapter(productAdapter);
        Log.d(TAG, "onCreateView: RecyclerView initialized");

        layoutCartBar = view.findViewById(R.id.layoutCartBar);
        layoutCartInfo = view.findViewById(R.id.layoutCartInfo);
        textViewTotalAmount = view.findViewById(R.id.textViewTotalAmount);
        textViewCartExpand = view.findViewById(R.id.textViewCartExpand);
        buttonCheckout = view.findViewById(R.id.buttonCheckout);
        progressBarOrdering = view.findViewById(R.id.progressBarOrdering);
        Log.d(TAG, "onCreateView: UI elements initialized");

        layoutCartInfo.setOnClickListener(v -> {
            // Toast.makeText(getContext(), "展开购物车详情 (待实现)", Toast.LENGTH_SHORT).show(); // 替换这行
            if (cartManager.getCartItems().isEmpty()) {
                Toast.makeText(getContext(), "购物车还是空的哦~", Toast.LENGTH_SHORT).show();
                return;
            }
            CartDetailBottomSheetFragment cartDetailSheet = CartDetailBottomSheetFragment.newInstance();
            cartDetailSheet.setCartDetailListener(this); // 设置监听器
            // 使用 getChildFragmentManager() 或 getParentFragmentManager()
            cartDetailSheet.show(getParentFragmentManager(), "CartDetailBottomSheet");
        });

        buttonCheckout.setOnClickListener(v -> {
            handleCheckout(); // 提取结算逻辑到单独方法
        });
        Log.d(TAG, "onCreateView FINISHED");
        return view;
    }

    // 处理结算按钮点击
    private void handleCheckout() {
        if (cartManager.getCartItems().isEmpty()) {
            Toast.makeText(getContext(), "购物车是空的哦~", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBarOrdering.setVisibility(View.VISIBLE); // 显示加载动画

        // 1. 获取当前用户ID (这里需要你自己实现获取登录用户ID的逻辑)
        // 假设你有一个方法可以获取当前登录用户的ID，例如从SharedPreferences或某个UserManager
        Integer currentUserId = getCurrentLoggedInUserId(); // 你需要实现这个方法
        if (currentUserId == null) {
            Toast.makeText(getContext(), "请先登录", Toast.LENGTH_SHORT).show();
            progressBarOrdering.setVisibility(View.GONE);
            // 可以跳转到登录页面
            // Intent intent = new Intent(getActivity(), LoginActivity.class);
            // startActivity(intent);
            return;
        }

        // 2. 构建 OrderRequestDto
        List<CartItem> cartItems = cartManager.getCartItems();
        List<OrderItemDto> orderItemDtos = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            orderItemDtos.add(new OrderItemDto(
                    cartItem.getId(),
                    cartItem.getProductType(),
                    cartItem.getQuantity(),
                    cartItem.getPrice(), // purchasePrice
                    cartItem.getSubtotal()
            ));
        }

        Double totalPrice = cartManager.getTotalAmountLiveData().getValue();
        if (totalPrice == null) totalPrice = 0.0; // 防御性编程

        OrderRequestDto orderRequest = new OrderRequestDto(currentUserId, totalPrice, orderItemDtos);

        // 3. 发送创建订单请求
        apiService.createOrder("Bearer " + top.mryan2005.takeoutorderingsystem.Mods.JWT.getToken(), orderRequest).enqueue(new Callback<ResponseMessage<Order>>() {
            @Override
            public void onResponse(Call<ResponseMessage<Order>> call, Response<ResponseMessage<Order>> response) {
                progressBarOrdering.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) { // 假设后端成功是200
                    Order createdOrder = response.body().getData();
                    Toast.makeText(getContext(), "订单创建成功！订单ID: " + createdOrder.getOrderId(), Toast.LENGTH_LONG).show();
                    Log.d(TAG, "Order created successfully. Order ID: " + createdOrder.getOrderId());
                    // 清空购物车
                    cartManager.clearCart();
                    // 可以跳转到订单成功页面或订单列表页面
                    // ...
                } else {
                    String errorMsg = "创建订单失败";
                    if (response.body() != null && response.body().getMessage() != null) {
                        errorMsg += ": " + response.body().getMessage();
                    } else if (response.errorBody() != null) {
                        try {
                            errorMsg += " (" + response.code() + "): " + response.errorBody().string();
                        } catch (IOException e) {
                            Log.e(TAG, "Error reading error body", e);
                        }
                    } else {
                        errorMsg += " (" + response.code() + ")";
                    }
                    Toast.makeText(getContext(), errorMsg, Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Failed to create order: " + errorMsg);
                }
            }

            @Override
            public void onFailure(Call<ResponseMessage<Order>> call, Throwable t) {
                progressBarOrdering.setVisibility(View.GONE);
                Toast.makeText(getContext(), "网络错误，订单创建失败: " + t.getMessage(), Toast.LENGTH_LONG).show();
                Log.e(TAG, "Network failure creating order", t);
            }
        });
    }

    // 这是一个示例方法，你需要根据你的登录逻辑来实现
    private Integer getCurrentLoggedInUserId() {
        // 示例：从SharedPreferences获取
        // SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getContext());
        // int userId = prefs.getInt("LOGGED_IN_USER_ID", -1); // -1 表示未登录或未找到
        // return (userId != -1) ? userId : null;

        // 暂时返回一个固定的ID用于测试，你需要替换它
        Log.w(TAG, "Using placeholder User ID for order creation. Implement actual user ID retrieval.");
        return Integer.valueOf(JWT.getUserId());
    }

    // 实现 CartDetailListener 接口方法
    @Override
    public void onCheckoutClickedFromSheet() {
        Log.d(TAG, "Checkout clicked from BottomSheet.");
        handleCheckout(); // 调用与主界面结算按钮相同的处理逻辑
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated called");
        observeCartChanges();
        fetchAllProducts();
    }

    private void observeCartChanges() {
        Log.d(TAG, "observeCartChanges called");
        cartManager.getTotalAmountLiveData().observe(getViewLifecycleOwner(), totalAmount -> {
            if (totalAmount != null) {
                Log.d(TAG, "Total amount observed: " + totalAmount);
                textViewTotalAmount.setText(String.format(Locale.getDefault(), "总计: ¥%.2f", totalAmount));
                layoutCartBar.setVisibility(totalAmount > 0 ? View.VISIBLE : View.GONE);
            } else {
                Log.d(TAG, "Total amount observed: null");
                layoutCartBar.setVisibility(View.GONE);
            }
        });

        cartManager.getCartItemsLiveData().observe(getViewLifecycleOwner(), cartItems -> {
            Log.d(TAG, "Cart items observed, count: " + (cartItems != null ? cartItems.size() : "null"));
            // 当购物车列表发生变化时，特别是变为空（例如清空购物车后）
            // 或者从详情页返回导致数量变化，都需要通知ProductAdapter刷新
            if (productAdapter != null) {
                // 这是一个全局刷新，对于清空操作是必要的，
                // 确保所有项的UI（数量、减号按钮）都更新为0或隐藏
                productAdapter.notifyDataSetChanged();
                Log.d(TAG, "ProductAdapter notified of dataset change due to cart items update.");
            }
        });
    }

    private void fetchAllProducts() {
        Log.d(TAG, "fetchAllProducts: CALLED");
        if (progressBarOrdering != null) {
            progressBarOrdering.setVisibility(View.VISIBLE);
            Log.d(TAG, "fetchAllProducts: ProgressBar VISIBLE");
        } else {
            Log.e(TAG, "fetchAllProducts: progressBarOrdering is NULL!");
            return; // 避免NPE
        }

        // 重置列表，防止数据累积（如果Fragment被重用）
        combosList.clear();
        menuItemsList.clear();
        pendingRequests[0] = 2; // 确保计数器正确

        // 1. 获取套餐
        Log.d(TAG, "fetchAllProducts: Fetching combos...");
        apiService.getAllAvailableCombos().enqueue(new Callback<ResponseMessage<List<Combo>>>() {
            @Override
            public void onResponse(Call<ResponseMessage<List<Combo>>> call, Response<ResponseMessage<List<Combo>>> response) {
                Log.d(TAG, "getAllAvailableCombos - onResponse. Code: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "getAllAvailableCombos - Success. Message: " + response.body().getMessage() + ", Code from body: " + response.body().getCode());
                    if (response.body().getData() != null) {
                        Log.d(TAG, "getAllAvailableCombos - Data size: " + response.body().getData().size());
                        combosList.addAll(response.body().getData());
                    } else {
                        Log.d(TAG, "getAllAvailableCombos - Data is null in response body.");
                    }
                } else {
                    Log.e(TAG, "Error fetching combos: " + response.code() + " " + response.message());
                    try {
                        if (response.errorBody() != null) {
                            Log.e(TAG, "Error body (combos): " + response.errorBody().string());
                        }
                    } catch (IOException e) {
                        Log.e(TAG, "Error reading error body (combos)", e);
                    }
                    if (getContext() != null) Toast.makeText(getContext(), "获取套餐失败: " + response.code(), Toast.LENGTH_SHORT).show();
                }
                handleRequestFinished();
            }

            @Override
            public void onFailure(Call<ResponseMessage<List<Combo>>> call, Throwable t) {
                Log.e(TAG, "Failure fetching combos: " + t.getMessage(), t);
                if (getContext() != null) Toast.makeText(getContext(), "网络错误 (套餐)", Toast.LENGTH_SHORT).show();
                handleRequestFinished();
            }
        });

        // 2. 获取单品
        Log.d(TAG, "fetchAllProducts: Fetching menu items...");
        apiService.getAllAvailableMenuItems().enqueue(new Callback<ResponseMessage<List<MenuItem>>>() {
            @Override
            public void onResponse(Call<ResponseMessage<List<MenuItem>>> call, Response<ResponseMessage<List<MenuItem>>> response) {
                Log.d(TAG, "getAllAvailableMenuItems - onResponse. Code: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "getAllAvailableMenuItems - Success. Message: " + response.body().getMessage() + ", Code from body: " + response.body().getCode());
                    if (response.body().getData() != null) {
                        Log.d(TAG, "getAllAvailableMenuItems - Data size: " + response.body().getData().size());
                        menuItemsList.addAll(response.body().getData());
                    } else {
                        Log.d(TAG, "getAllAvailableMenuItems - Data is null in response body.");
                    }
                } else {
                    Log.e(TAG, "Error fetching menu items: " + response.code() + " " + response.message());
                    try {
                        if (response.errorBody() != null) {
                            Log.e(TAG, "Error body (menu items): " + response.errorBody().string());
                        }
                    } catch (IOException e) {
                        Log.e(TAG, "Error reading error body (menu items)", e);
                    }
                    if (getContext() != null) Toast.makeText(getContext(), "获取单品失败: " + response.code(), Toast.LENGTH_SHORT).show();
                }
                handleRequestFinished();
            }

            @Override
            public void onFailure(Call<ResponseMessage<List<MenuItem>>> call, Throwable t) {
                Log.e(TAG, "Failure fetching menu items: " + t.getMessage(), t);
                if (getContext() != null) Toast.makeText(getContext(), "网络错误 (单品)", Toast.LENGTH_SHORT).show();
                handleRequestFinished();
            }
        });
    }

    private synchronized void handleRequestFinished() {
        pendingRequests[0]--;
        Log.d(TAG, "handleRequestFinished: pendingRequests count = " + pendingRequests[0]);
        if (pendingRequests[0] == 0) {
            Log.d(TAG, "handleRequestFinished: All requests finished. Calling prepareAndShowData.");
            if (getView() != null) { // Ensure fragment view is still available
                getView().post(this::prepareAndShowData); // Ensure UI updates on main thread
            } else {
                Log.e(TAG, "handleRequestFinished: View is null, cannot call prepareAndShowData.");
            }
        }
    }


    private void prepareAndShowData() {
        Log.d(TAG, "prepareAndShowData: CALLED");
        if (progressBarOrdering != null) {
            progressBarOrdering.setVisibility(View.GONE);
            Log.d(TAG, "prepareAndShowData: ProgressBar GONE");
        } else {
            Log.e(TAG, "prepareAndShowData: progressBarOrdering is NULL!");
        }

        // 确保 displayList 在这里被正确操作
        List<Object> newDisplayList = new ArrayList<>(); // 使用新的列表，而不是修改adapter持有的旧列表

        Log.d(TAG, "prepareAndShowData: combosList size: " + combosList.size() + ", menuItemsList size: " + menuItemsList.size());

        if (!combosList.isEmpty()) {
            newDisplayList.add("超值套餐");
            newDisplayList.addAll(combosList);
        }

        if (!menuItemsList.isEmpty()) {
            newDisplayList.add("美味单品");
            newDisplayList.addAll(menuItemsList);
        }
        Log.d(TAG, "prepareAndShowData: newDisplayList populated. New size: " + newDisplayList.size());

        if (newDisplayList.isEmpty()){
            if (getContext() != null) Toast.makeText(getContext(), "暂无可点商品", Toast.LENGTH_LONG).show();
            Log.d(TAG, "prepareAndShowData: displayList is empty, showing toast.");
        }

        if (productAdapter != null) {
            productAdapter.updateData(newDisplayList); // 更新Adapter的数据
            Log.d(TAG, "prepareAndShowData: productAdapter.updateData called.");
        } else {
            Log.e(TAG, "prepareAndShowData: productAdapter is NULL!");
        }

        // 初始化时，根据购物车总金额决定底部栏是否显示
        Double currentTotal = cartManager.getTotalAmountLiveData().getValue();
        if (currentTotal != null && currentTotal > 0) {
            if (layoutCartBar != null) layoutCartBar.setVisibility(View.VISIBLE);
            Log.d(TAG, "prepareAndShowData: Cart bar VISIBLE");
        } else {
            if (layoutCartBar != null) layoutCartBar.setVisibility(View.GONE);
            Log.d(TAG, "prepareAndShowData: Cart bar GONE");
        }
    }

    @Override
    public void onProductItemClicked(Object product, String productType) {
        Log.d(TAG, "onProductItemClicked: " + ((product instanceof MenuItem) ? ((MenuItem)product).getName() : ((Combo)product).getName()) + " (Type: " + productType + ")");

        ProductDetailDialogFragment dialogFragment = null;
        if ("single".equals(productType) && product instanceof MenuItem) {
            dialogFragment = ProductDetailDialogFragment.newInstance((MenuItem) product);
        } else if ("combo".equals(productType) && product instanceof Combo) {
            dialogFragment = ProductDetailDialogFragment.newInstance((Combo) product);
        }

        if (dialogFragment != null) {
            // 使用 getChildFragmentManager() 如果 MenuFragment 是嵌套在另一个 Fragment 中的，
            // 或者使用 getParentFragmentManager() (或 getActivity().getSupportFragmentManager()) 如果 MenuFragment 是顶层 Fragment。
            // 对于 ViewPager2 中的 Fragment，通常使用 getChildFragmentManager() 或 requireActivity().getSupportFragmentManager()
            dialogFragment.show(getParentFragmentManager(), "ProductDetailDialog");
        } else {
            Log.e(TAG, "Failed to create dialog fragment for product type: " + productType);
            if (getContext() != null) Toast.makeText(getContext(), "无法显示详情", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called");
        if (productAdapter != null) {
            // 当Fragment重新可见时，购物车数据可能已更新，
            // 通知Adapter数据可能已更改，它会在onBindViewHolder时重新从CartManager获取数量
            productAdapter.notifyDataSetChanged();
            Log.d(TAG, "ProductAdapter notified of dataset change in onResume.");
        }
        // 确保底部栏状态正确
        Double currentTotal = cartManager.getTotalAmountLiveData().getValue();
        if (layoutCartBar != null) {
            if (currentTotal != null && currentTotal > 0) {
                layoutCartBar.setVisibility(View.VISIBLE);
                if (textViewTotalAmount != null)
                    textViewTotalAmount.setText(String.format(Locale.getDefault(), "总计: ¥%.2f", currentTotal));
            } else {
                layoutCartBar.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void onDestroyView() {
        Log.d(TAG, "onDestroyView called");
        // 移除LiveData观察者，防止内存泄漏
        if (cartManager != null) {
            cartManager.getTotalAmountLiveData().removeObservers(getViewLifecycleOwner());
            cartManager.getCartItemsLiveData().removeObservers(getViewLifecycleOwner());
        }
        // 将Adapter置空，帮助GC
        if (recyclerViewProducts != null) {
            recyclerViewProducts.setAdapter(null);
        }
        productAdapter = null;
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        Log.d(TAG, "onDestroy called");
        super.onDestroy();
    }
}
