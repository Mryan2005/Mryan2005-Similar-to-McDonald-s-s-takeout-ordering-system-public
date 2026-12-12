package top.takeoutorderingsystem.backend.repository;

import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import top.takeoutorderingsystem.backend.pojo.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Order> findLockedById(Integer id);

    List<Order> findByUserId(Integer userId);
    List<Order> findTop5ByOrderByCreatedAtDescIdDesc();
    long countByStatus(String status);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.orderItems ORDER BY o.createdAt DESC, o.id DESC")
    List<Order> findAllWithOrderItems();

    @Query("""
            select sum(o.totalPrice) from Order o
            where o.status = 'completed' and o.isPaid = true
              and o.updatedAt >= :start and o.updatedAt < :end
            """)
    Optional<BigDecimal> salesBetween(LocalDateTime start, LocalDateTime end);
}
