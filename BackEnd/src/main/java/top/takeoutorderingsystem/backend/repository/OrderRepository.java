package top.takeoutorderingsystem.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.OrderItem;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    Optional<Order> findLockedById(Integer id);

    boolean existsByIdAndUserId(Integer id, Integer userId);
    List<Order> findByUserIdOrderByCreatedAtDescIdDesc(Integer uid);

    // 正确的主键查询（返回单个实体）
    @Query("SELECT oi FROM OrderItem oi WHERE oi.id = :itemId")
    Optional<OrderItem> findByOrderId(@Param("itemId") Long itemId);

    // 查询某个订单的所有商品项（更清晰的方法名）
    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.id = :orderId")
    List<OrderItem> findByItemId(@Param("orderId") Long orderId);
}