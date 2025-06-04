package top.takeoutorderingsystem.backend.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import top.takeoutorderingsystem.backend.pojo.Discount;
import top.takeoutorderingsystem.backend.pojo.MenuItem;
import top.takeoutorderingsystem.backend.service.DiscountService;
import top.takeoutorderingsystem.backend.service.MenuService;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;

import java.util.List;

import org.springframework.web.bind.annotation.RestController;


@RestController // 推荐
@RequestMapping("/public/home") // 为首页相关API设置一个基础路径
public class IndexController {

    @Autowired
    private MenuService menuService;

    @Autowired
    private DiscountService discountService;

    // 1. 获取最新推出的菜品 (前3项)
    @GetMapping("/newest-menu-items")
    public ResponseMessage<List<MenuItem>> getNewestMenuItems() {
        List<MenuItem> items = menuService.getNewestMenuItems();
        return ResponseMessage.success(items);
    }

    // 2. 获取当前的优惠福利 (打乱顺序)
    @GetMapping("/discounts")
    public ResponseMessage<List<Discount>> getDiscounts() {
        List<Discount> discounts = discountService.getAllDiscountsShuffled();
        return ResponseMessage.success(discounts);
    }
}