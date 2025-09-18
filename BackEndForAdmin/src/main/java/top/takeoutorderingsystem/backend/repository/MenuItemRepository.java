package top.takeoutorderingsystem.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import top.takeoutorderingsystem.backend.pojo.MenuItem;

import java.util.Collection;
import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Integer> {
    List<MenuItem> findTop3ByIsAvailableOrderByCreatedAtDesc(Boolean isAvailable);
    List<MenuItem> findAllById(Iterable<Integer> ids);
}