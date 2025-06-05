package top.takeoutorderingsystem.backend.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.takeoutorderingsystem.backend.pojo.Combo;
import top.takeoutorderingsystem.backend.pojo.MenuItem;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;
import top.takeoutorderingsystem.backend.service.ComboService;
import top.takeoutorderingsystem.backend.service.MenuService;

import java.util.List;

@RestController
@RequestMapping("/public/products") // 新的基础路径
public class ProductController {

    @Autowired
    private MenuService menuService;

    @Autowired
    private ComboService comboService;

    // 获取所有可用的单品
    @GetMapping("/menu-items")
    public ResponseMessage<List<MenuItem>> getAllAvailableMenuItems() {
        List<MenuItem> items = menuService.getAllAvailableMenuItems();
        return ResponseMessage.success(items);
    }

    // 获取所有可用的套餐
    @GetMapping("/combos")
    public ResponseMessage<List<Combo>> getAllAvailableCombos() {
        List<Combo> combos = comboService.getAllAvailableCombos();
        return ResponseMessage.success(combos);
    }
}