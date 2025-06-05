package top.mryan2005.takeoutorderingsystem;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import top.mryan2005.takeoutorderingsystem.Mods.MenuItem;
import top.mryan2005.takeoutorderingsystem.Mods.Discount;
import top.mryan2005.takeoutorderingsystem.Mods.NewMenuItemsAdapter;
import top.mryan2005.takeoutorderingsystem.Mods.DiscountsAdapter;
import top.mryan2005.takeoutorderingsystem.Mods.ApiClient;
import top.mryan2005.takeoutorderingsystem.Mods.ApiService;
import top.mryan2005.takeoutorderingsystem.Mods.ResponseMessage;

public class Index extends Fragment {

    private static final String TAG = "IndexFragment";

    private ViewPager2 viewPagerNewItems;
    private NewMenuItemsAdapter newMenuItemsAdapter;
    private List<MenuItem> newMenuItemsList = new ArrayList<>();

    private RecyclerView recyclerViewDiscounts;
    private DiscountsAdapter discountsAdapter;
    private List<Discount> discountsList = new ArrayList<>();

    private ApiService apiService;
    private ProgressBar progressBar;
    private TabLayout tabLayoutIndicator;
    private Handler autoScrollHandler;
    private Runnable autoScrollRunnable;
    private static final long AUTO_SCROLL_DELAY_MS = 3000; // 自动滚动间隔，例如3秒
    private boolean isUserInteracting = false; // 标记用户是否正在手动滑动
    private int currentViewPagerPage = 0; // 用于跟踪当前页面，以便正确循环

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_index, container, false);

        apiService = ApiClient.getClient().create(ApiService.class);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewPagerNewItems = view.findViewById(R.id.viewPagerNewItems);
        recyclerViewDiscounts = view.findViewById(R.id.recyclerViewDiscounts);
        progressBar = view.findViewById(R.id.progressBar);
        tabLayoutIndicator = view.findViewById(R.id.tabLayoutIndicator);

        setupNewItemsCarousel();
        setupDiscountsRecyclerView();

        autoScrollHandler = new Handler(Looper.getMainLooper());
        autoScrollRunnable = new Runnable() {
            @Override
            public void run() {
                if (viewPagerNewItems != null && newMenuItemsAdapter != null && newMenuItemsAdapter.getItemCount() > 1 && !isUserInteracting) {
                    currentViewPagerPage = viewPagerNewItems.getCurrentItem();
                    currentViewPagerPage++;
                    if (currentViewPagerPage >= newMenuItemsAdapter.getItemCount()) {
                        currentViewPagerPage = 0; // 循环到第一页
                    }
                    viewPagerNewItems.setCurrentItem(currentViewPagerPage, true); // true 表示平滑滚动
                }
                // 再次调度自己
                if (newMenuItemsAdapter != null && newMenuItemsAdapter.getItemCount() > 1) { // 只有多于1项时才继续调度
                    autoScrollHandler.postDelayed(this, AUTO_SCROLL_DELAY_MS);
                }
            }
        };

        // 添加用户交互监听，当用户手动滑动时暂停自动滚动
        if (viewPagerNewItems != null) {
            viewPagerNewItems.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageScrollStateChanged(int state) {
                    super.onPageScrollStateChanged(state);
                    if (state == ViewPager2.SCROLL_STATE_DRAGGING) {
                        isUserInteracting = true;
                        stopAutoScroll(); // 用户开始拖动时停止自动滚动
                    } else if (state == ViewPager2.SCROLL_STATE_IDLE && isUserInteracting) {
                        // 用户停止拖动后，可以考虑延迟一段时间再恢复自动滚动
                        isUserInteracting = false;
                        // 延迟启动，给用户一些时间查看当前页
                        autoScrollHandler.postDelayed(() -> {
                            if (!isUserInteracting) startAutoScroll(); // 再次检查，以防用户又开始滑动
                        }, AUTO_SCROLL_DELAY_MS * 2); // 例如，等待两倍的滚动间隔
                    }
                }
            });
        }

        fetchNewestMenuItems(); // 这个方法里会根据数据量启动自动滚动
        fetchDiscounts();
    }

    private void startAutoScroll() {
        if (autoScrollHandler != null && autoScrollRunnable != null && newMenuItemsAdapter != null && newMenuItemsAdapter.getItemCount() > 1) {
            Log.d(TAG, "Starting auto scroll.");
            stopAutoScroll(); // 先停止任何已有的，确保只有一个在运行
            autoScrollHandler.postDelayed(autoScrollRunnable, AUTO_SCROLL_DELAY_MS);
        } else {
            Log.d(TAG, "Not starting auto scroll. Item count: " + (newMenuItemsAdapter != null ? newMenuItemsAdapter.getItemCount() : "null adapter"));
        }
    }

    private void stopAutoScroll() {
        if (autoScrollHandler != null && autoScrollRunnable != null) {
            Log.d(TAG, "Stopping auto scroll.");
            autoScrollHandler.removeCallbacks(autoScrollRunnable);
        }
    }

    private void setupNewItemsCarousel() {
        newMenuItemsAdapter = new NewMenuItemsAdapter(requireContext(), newMenuItemsList);
        viewPagerNewItems.setAdapter(newMenuItemsAdapter);

        new TabLayoutMediator(tabLayoutIndicator, viewPagerNewItems, (tab, position) -> {
        }).attach();
    }

    private void setupDiscountsRecyclerView() {
        recyclerViewDiscounts.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        discountsAdapter = new DiscountsAdapter(discountsList);
        recyclerViewDiscounts.setAdapter(discountsAdapter);
    }

    private void fetchNewestMenuItems() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        apiService.getNewestMenuItems().enqueue(new Callback<ResponseMessage<List<MenuItem>>>() {
            @Override
            public void onResponse(@NonNull Call<ResponseMessage<List<MenuItem>>> call, @NonNull Response<ResponseMessage<List<MenuItem>>> response) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                if (!isAdded()) return;

                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<MenuItem> itemsFromServer = response.body().getData();
                    newMenuItemsList.clear();

                    if (itemsFromServer.isEmpty()) {
                        Toast.makeText(requireContext(), "暂无新品推荐", Toast.LENGTH_SHORT).show();
                        if (tabLayoutIndicator != null) tabLayoutIndicator.setVisibility(View.GONE);
                    } else if (itemsFromServer.size() == 1) {
                        newMenuItemsList.add(itemsFromServer.get(0));
                        if (tabLayoutIndicator != null) tabLayoutIndicator.setVisibility(View.GONE);
                    } else if (itemsFromServer.size() == 2) {
                        newMenuItemsList.add(itemsFromServer.get(0));
                        newMenuItemsList.add(itemsFromServer.get(1));
                        newMenuItemsList.add(itemsFromServer.get(0));
                        if (tabLayoutIndicator != null) tabLayoutIndicator.setVisibility(View.VISIBLE);
                    } else {
                        newMenuItemsList.addAll(itemsFromServer);
                        if (tabLayoutIndicator != null) tabLayoutIndicator.setVisibility(View.VISIBLE);
                    }
                    newMenuItemsAdapter.notifyDataSetChanged();

                    if (tabLayoutIndicator != null) {
                        tabLayoutIndicator.setVisibility(newMenuItemsList.size() > 1 ? View.VISIBLE : View.GONE);
                    }

                    if (newMenuItemsList.size() > 1) {
                        viewPagerNewItems.setCurrentItem(0, false); // 确保从第一页开始
                        currentViewPagerPage = 0;
                        startAutoScroll();
                    } else {
                        stopAutoScroll();
                    }

                } else {
                    Log.e(TAG, "Error fetching newest items: " + response.code() + " " + response.message());
                    Toast.makeText(requireContext(), "获取新品失败: " + response.message(), Toast.LENGTH_SHORT).show();
                    stopAutoScroll(); // 获取失败也停止滚动
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseMessage<List<MenuItem>>> call, @NonNull Throwable t) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                if (!isAdded()) return;

                Log.e(TAG, "Failure fetching newest items: ", t);
                Toast.makeText(requireContext(), "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                stopAutoScroll(); // 获取失败也停止滚动
            }
        });
    }

    private void fetchDiscounts() {

        apiService.getDiscounts().enqueue(new Callback<ResponseMessage<List<Discount>>>() {
            @Override
            public void onResponse(@NonNull Call<ResponseMessage<List<Discount>>> call, @NonNull Response<ResponseMessage<List<Discount>>> response) {
                if (!isAdded()) return;

                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    discountsList.clear();
                    discountsList.addAll(response.body().getData());
                    discountsAdapter.notifyDataSetChanged();
                    if (discountsList.isEmpty()) {
                        Toast.makeText(requireContext(), "暂无优惠活动", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.e(TAG, "Error fetching discounts: " + response.code() + " " + response.message());
                    Toast.makeText(requireContext(), "获取优惠失败: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseMessage<List<Discount>>> call, @NonNull Throwable t) {
                if (!isAdded()) return;

                Log.e(TAG, "Failure fetching discounts: ", t);
                Toast.makeText(requireContext(), "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // 当 Fragment 可见时，如果数据已加载且有多项，则启动自动滚动
        if (newMenuItemsList != null && newMenuItemsList.size() > 1 && !isUserInteracting) {
            startAutoScroll();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // 当 Fragment 不再可见时，停止自动滚动
        stopAutoScroll();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopAutoScroll(); // 确保在视图销毁时停止
        autoScrollHandler = null; // 清理 handler
        autoScrollRunnable = null; // 清理 runnable
        viewPagerNewItems = null;
        recyclerViewDiscounts = null;
        progressBar = null;
        tabLayoutIndicator = null;
    }
}