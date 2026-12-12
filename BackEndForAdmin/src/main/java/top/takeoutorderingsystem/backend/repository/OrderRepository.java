package top.takeoutorderingsystem.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import top.takeoutorderingsystem.backend.pojo.Order;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    Optional<Order> findLockedById(Integer id);

    List<Order> findByUserId(Integer userId);
    List<Order> findByStatus(String status);
    List<Order> findByIsPaid(Boolean isPaid);
    List<Order> findTop5ByOrderByCreatedAtDesc();
    Long countByStatus(String status);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.orderItems ORDER BY o.createdAt DESC, o.id DESC")
    List<Order> findAllWithOrderItems();
}
