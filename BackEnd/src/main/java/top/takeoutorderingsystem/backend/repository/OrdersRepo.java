package top.takeoutorderingsystem.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import top.takeoutorderingsystem.backend.pojo.Orders;

@Repository
public interface OrdersRepo extends JpaRepository<Orders, Long>{
    Orders findByUID(Integer uid);
}
