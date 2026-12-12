package top.takeoutorderingsystem.backend.Initializer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import top.takeoutorderingsystem.backend.pojo.Discount;
import top.takeoutorderingsystem.backend.repository.DiscountRepository;

import jakarta.annotation.PostConstruct;

@Component
public class DiscountInitializer {

    @Autowired
    private DiscountRepository discountRepository;

    @PostConstruct
    public void insertDefaultDiscount() {
        if (!discountRepository.existsByName("满30减3")) {
            Discount discount = new Discount();
            discount.setDescription("菜品总价达到30元减3元");
            discount.setLimitAmount(30.0);
            discount.setName("满30减3");
            discount.setValue(3.0);
            discountRepository.save(discount);
            System.out.println("默认折扣已插入");
        } else {
            System.out.println("折扣已存在，无需插入");
        }
    }
}