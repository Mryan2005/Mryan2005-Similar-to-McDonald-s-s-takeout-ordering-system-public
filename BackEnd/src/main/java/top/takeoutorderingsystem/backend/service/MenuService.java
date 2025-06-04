package top.takeoutorderingsystem.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.pojo.MenuItem;
import top.takeoutorderingsystem.backend.repository.MenuItemRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MenuService {
    @Autowired
    private MenuItemRepository menuItemRepository;

    @Value("${app.base-url:http://localhost:8081}") // 提供一个默认值
    private String baseUrl;

    public List<MenuItem> getNewestMenuItems() {
        List<MenuItem> items = menuItemRepository.findTop3ByIsAvailableOrderByCreatedAtDesc(true);
        return items.stream().peek(item -> {
            if (item.getImageUrl() != null && !item.getImageUrl().startsWith("http")) {
                item.setImageUrl(baseUrl + "/uploads/" + item.getImageUrl());
            }
        }).collect(Collectors.toList());
    }

    public List<MenuItem> getAllAvailableMenuItems() {
        List<MenuItem> items = menuItemRepository.findAllByIsAvailable(true);
        return items.stream().peek(item -> {
            if (item.getImageUrl() != null && !item.getImageUrl().startsWith("http") && !item.getImageUrl().isEmpty()) {
                item.setImageUrl(baseUrl + "/uploads/" + item.getImageUrl());
            }
        }).collect(Collectors.toList());
    }
}