package top.takeoutorderingsystem.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import top.takeoutorderingsystem.backend.pojo.Employee;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    // 可根据需要添加自定义查询方法，例如：
    Employee findByPhone(String phone);

    long countByDeleted(Boolean active);
}