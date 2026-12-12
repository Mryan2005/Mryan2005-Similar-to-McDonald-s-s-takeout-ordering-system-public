package top.takeoutorderingsystem.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import top.takeoutorderingsystem.backend.pojo.Discount;

@Repository
public interface DiscountRepository extends JpaRepository<Discount, Integer> {
    boolean existsByName(String name);
}