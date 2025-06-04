package top.takeoutorderingsystem.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import top.takeoutorderingsystem.backend.pojo.Combo;

@Repository
public interface ComboRepository extends JpaRepository<Combo, Integer> {
}