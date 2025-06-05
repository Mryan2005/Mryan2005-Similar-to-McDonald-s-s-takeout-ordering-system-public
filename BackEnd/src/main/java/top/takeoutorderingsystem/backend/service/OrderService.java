package top.takeoutorderingsystem.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.OrderItems;
import top.takeoutorderingsystem.backend.repository.OrderRepository;
import top.takeoutorderingsystem.backend.repository.UserRepo;

import java.util.List;

@Service
public class OrderService {
    @Autowired
    OrderRepository orderRepo;

    @Override
    public List<OrderItems> getInfo(Integer itemid) {
        return orderRepo.findByItemId(itemid);
    }
}
