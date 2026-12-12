package top.takeoutorderingsystem.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDateTime;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.pojo.MenuItem;
import top.takeoutorderingsystem.backend.repository.MenuItemRepository;

import java.util.List;


@Service
public class MenuService {
    @Autowired
    private MenuItemRepository menuItemRepository;

    public List<MenuItem> getAllMenu() {
        return menuItemRepository.findAll();
    }

    private MenuItem find(Integer id) {
        if (id == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "缺少菜品编号");
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "菜品不存在"));
    }

    private MenuItem save(MenuItem item, MenuItem previous) {
        if (item.getName() == null || item.getName().isBlank() || item.getPrice() == null
                || item.getPrice().signum() <= 0 || (item.getCount() != null && item.getCount() < 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请检查菜品名称、价格和库存");
        }
        LocalDateTime now = LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
        item.setCreatedAt(previous == null ? now : previous.getCreatedAt());
        if (item.getOriginalPrice() != null && item.getOriginalPrice().signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "原价不能为负数");
        }
        item.setUpdatedAt(now);
        if (item.getIsAvailable() == null) item.setIsAvailable(previous == null || Boolean.TRUE.equals(previous.getIsAvailable()));
        if (item.getIsFeatured() == null) item.setIsFeatured(previous != null && Boolean.TRUE.equals(previous.getIsFeatured()));
        if (item.getCount() == null) item.setCount(previous == null ? Integer.valueOf(0) : previous.getCount());
        return menuItemRepository.save(item);
    }

    public MenuItem addMenuItem(MenuItem item) {
        item.setId(null);
        return save(item, null);
    }

    @Transactional
    public MenuItem updateMenuItem(MenuItem item) {
        return save(item, find(item.getId()));
    }

    public void deleteMenuItem(Integer id) {
        menuItemRepository.delete(find(id));
    }

    public Long getMenuItemCount() {
        return menuItemRepository.count();
    }

    public Long getMenuItemCountIsAvailable() {
        return menuItemRepository.findAll().stream().filter(item -> Boolean.TRUE.equals(item.getIsAvailable())).count();
    }
}
