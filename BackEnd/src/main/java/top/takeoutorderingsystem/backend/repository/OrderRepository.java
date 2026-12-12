package top.takeoutorderingsystem.backend.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import top.takeoutorderingsystem.backend.pojo.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Order> findLockedByIdAndUserId(Integer id, Integer userId);

    @EntityGraph(attributePaths = "orderItems")
    Optional<Order> findByIdAndUserId(Integer id, Integer userId);

    @EntityGraph(attributePaths = "orderItems")
    List<Order> findByUserIdOrderByCreatedAtDescIdDesc(Integer uid);
}
