package top.mryan2005.takeoutorderingsystem;

import android.os.Bundle;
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

        fetchNewestMenuItems();
        fetchDiscounts();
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

                } else {
                    Log.e(TAG, "Error fetching newest items: " + response.code() + " " + response.message());
                    Toast.makeText(requireContext(), "获取新品失败: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseMessage<List<MenuItem>>> call, @NonNull Throwable t) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                if (!isAdded()) return;

                Log.e(TAG, "Failure fetching newest items: ", t);
                Toast.makeText(requireContext(), "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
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
    public void onDestroyView() {
        super.onDestroyView();
        viewPagerNewItems = null;
        recyclerViewDiscounts = null;
        progressBar = null;
        tabLayoutIndicator = null;
    }
}