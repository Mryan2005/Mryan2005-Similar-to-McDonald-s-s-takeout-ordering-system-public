package top.takeoutorderingsystem.backend.Controller;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import top.takeoutorderingsystem.backend.pojo.MenuItem;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;
import top.takeoutorderingsystem.backend.pojo.dto.MenuItemDto;
import top.takeoutorderingsystem.backend.service.MenuService;

import java.util.List;

@RestController
public class MenuController {
    @Autowired
    MenuService menuService;

    @GetMapping("/api/menu/getAll")
    public ResponseMessage<List<MenuItem>> getAllMenuItems() {
        return new ResponseMessage<>(200, "菜单项获取成功", menuService.getAllMenu());
    }

    @PostMapping("/api/menu/add")
    public ResponseMessage<MenuItem> addMenuItem(@RequestBody MenuItemDto menuItemDto) {
        MenuItem menuItem = new MenuItem();
        BeanUtils.copyProperties(menuItemDto, menuItem);
        MenuItem savedItem = menuService.addMenuItem(menuItem);
        return new ResponseMessage<>(200, "菜单项添加成功", savedItem);
    }

    @PutMapping("/api/menu/update")
    public ResponseMessage<MenuItem> updateMenuItem(@RequestBody MenuItem menuItem) {
        MenuItem updatedItem = menuService.updateMenuItem(menuItem);
        return new ResponseMessage<>(200, "菜单项更新成功", updatedItem);
    }

    @DeleteMapping("/api/menu/delete/{id}")
    public ResponseMessage<String> deleteMenuItem(@PathVariable Integer id) {
        menuService.deleteMenuItem(id);
        return new ResponseMessage<>(200, "菜单项删除成功", "删除成功");
    }

    @GetMapping("/api/menu/count")
    public ResponseMessage<Long> getMenuItemCount() {
        Long count = menuService.getMenuItemCount();
        return new ResponseMessage<>(200, "菜单项统计获取成功", count);
    }

    @GetMapping("/api/menu/countAvailable")
    public ResponseMessage<Long> getAvailableMenuItemCount() {
        Long count = menuService.getMenuItemCountIsAvailable();
        return new ResponseMessage<>(200, "可用菜单项统计获取成功", count);
    }
}
