package top.takeoutorderingsystem.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.pojo.Discount;
import top.takeoutorderingsystem.backend.repository.DiscountRepository;

import java.util.Collections;
import java.util.List;

@Service
public class DiscountService {

    @Autowired
    private DiscountRepository discountRepository;

    public List<Discount> getAllDiscountsShuffled() {
        List<Discount> discounts = discountRepository.findAll();
        Collections.shuffle(discounts);
        return discounts;
    }
}