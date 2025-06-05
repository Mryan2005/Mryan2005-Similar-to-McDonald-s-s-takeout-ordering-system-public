package top.takeoutorderingsystem.backend.Initializer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import top.takeoutorderingsystem.backend.pojo.MenuItem;
import top.takeoutorderingsystem.backend.repository.MenuItemRepository;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class MenuItemInitializer {

    @Autowired
    private MenuItemRepository menuItemRepository;

    @PostConstruct
    public void insertDefaultMenuItems() {
        createMenuItemIfNotExists(0, "番茄炒蛋", "好吃", new BigDecimal("9.99"), "主菜", true, "fqcd.png",
                LocalDateTime.of(2025, 6, 3, 15, 45, 15), null, false, "番茄 蛋 白砂糖", 10);

        createMenuItemIfNotExists(1, "红烧肉", "肉香浓郁", new BigDecimal("12.99"), "主菜", true, "hsr.png",
                LocalDateTime.of(2025, 6, 4, 10, 40, 16), null, true, "五花肉 酱油", 10);

        createMenuItemIfNotExists(2, "紫菜蛋花汤", "好喝", new BigDecimal("6.99"), "主菜", true, "zcdht.png",
                LocalDateTime.of(2025, 6, 4, 11, 22, 8), null, false, "紫菜 蛋 水", 10);

        createMenuItemIfNotExists(3, "可乐", "可乐 300ml", new BigDecimal("2.99"), "饮料", true, "kll.png",
                LocalDateTime.of(2025, 6, 4, 11, 55, 36), null, false, "可乐", 10);
    }

    private void createMenuItemIfNotExists(Integer id, String name, String description, BigDecimal price, String category,
                                           Boolean isAvailable, String imageUrl, LocalDateTime createdAt, LocalDateTime updatedAt,
                                           Boolean isFeatured, String ingredients, Integer count) {
        Optional<MenuItem> existingItem = menuItemRepository.findById(id);
        if (existingItem.isEmpty()) {
            MenuItem menuItem = new MenuItem(id, name, description, price, category, isAvailable, imageUrl,
                    createdAt, updatedAt, isFeatured, ingredients, count);
            menuItemRepository.save(menuItem);
            System.out.println("菜单项 " + name + " 已插入");
        } else {
            System.out.println("菜单项 " + name + " 已存在，无需插入");
        }
    }
}