package top.takeoutorderingsystem.backend.service;

import java.math.BigDecimal;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.pojo.OrderItem;
import top.takeoutorderingsystem.backend.repository.ComboRepository;
import top.takeoutorderingsystem.backend.repository.MenuItemRepository;

@Service
@RequiredArgsConstructor
public class ProductCatalog {
    private final MenuItemRepository menu;
    private final ComboRepository combos;

    public record Key(String type, Integer id) {
        static Key from(OrderItem line) {
            return new Key(line.getProductType(), line.getProductId());
        }
    }

    public record Product(String name, String imageUrl, BigDecimal price, boolean available) {}

    // 单品和套餐各用一个查询，不能仅用数字 ID 作为键。
    public Map<Key, Product> load(Collection<Key> keys) {
        Set<Integer> singles = new HashSet<>();
        Set<Integer> meals = new HashSet<>();
        for (Key key : keys) {
            if (key.id() == null) continue;
            if ("single".equals(key.type())) singles.add(key.id());
            if ("combo".equals(key.type())) meals.add(key.id());
        }
        Map<Key, Product> products = new HashMap<>();
        if (!singles.isEmpty()) {
            menu.findAllById(singles).forEach(item -> products.put(new Key("single", item.getId()),
                    new Product(item.getName(), item.getImageUrl(), item.getPrice(), Boolean.TRUE.equals(item.getIsAvailable()))));
        }
        if (!meals.isEmpty()) {
            combos.findAllById(meals).forEach(item -> products.put(new Key("combo", item.getId()),
                    new Product(item.getName(), item.getImageUrl(), item.getPrice(), Boolean.TRUE.equals(item.getIsAvailable()))));
        }
        return products;
    }

    public record Display(String name, String imageUrl) {}

    // 新订单使用快照。仅为缺失快照的旧订单回查目录，价格仍取订单明细。
    public record History(Map<Key, Product> fallback) {
        public Display display(OrderItem line) {
            if (line.getProductName() != null) return new Display(line.getProductName(), line.getImageUrl());
            Product product = fallback.get(Key.from(line));
            return product == null ? new Display("已下架商品", line.getImageUrl())
                    : new Display(product.name(), product.imageUrl());
        }
    }

    public History history(Collection<OrderItem> lines) {
        return new History(load(lines.stream().filter(line -> line.getProductName() == null)
                .map(Key::from).toList()));
    }
}
