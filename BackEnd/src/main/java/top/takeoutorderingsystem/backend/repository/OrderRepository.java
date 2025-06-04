package top.takeoutorderingsystem.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import top.takeoutorderingsystem.backend.pojo.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    Order findByUserId(Integer uid);
}