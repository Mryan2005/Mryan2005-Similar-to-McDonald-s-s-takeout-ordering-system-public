package top.takeoutorderingsystem.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.User;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {
    User findByUsername(String username);
    User findById(Integer id);
    User findByPhone(String phone);
}