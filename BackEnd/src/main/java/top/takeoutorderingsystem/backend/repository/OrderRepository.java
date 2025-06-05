package top.takeoutorderingsystem.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.OrderItems;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    List<Order> findByUserId(Integer uid);

    @Query("SELECT oi FROM OrderItems oi WHERE oi.itemId = :itemId")
    List<OrderItems> findByItemId(@Param("itemId") Integer itemId);
}