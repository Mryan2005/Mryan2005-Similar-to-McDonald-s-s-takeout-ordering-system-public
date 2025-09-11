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

    public List<MenuItem> getAllMenu() {
        return menuItemRepository.findAll();
    }

    public MenuItem addMenuItem(MenuItem menuItem) {
        return menuItemRepository.save(menuItem);
    }

    public MenuItem updateMenuItem(MenuItem menuItem) {
        return menuItemRepository.save(menuItem);
    }

    public void deleteMenuItem(Long id) {
        menuItemRepository.deleteById(id.intValue());
    }

    public Long getMenuItemCount() {
        return menuItemRepository.count();
    }

    public Long getMenuItemCountIsAvailable() {
        return menuItemRepository.findAll().stream().filter(MenuItem::getIsAvailable).count();
    }
}