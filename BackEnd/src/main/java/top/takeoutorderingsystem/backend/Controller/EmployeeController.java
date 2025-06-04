package top.takeoutorderingsystem.backend.Controller;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import top.takeoutorderingsystem.backend.pojo.Employee;
import top.takeoutorderingsystem.backend.pojo.dto.EmployeeDto;
import top.takeoutorderingsystem.backend.repository.EmployeeRepository;

import java.util.List;

@RestController
public class EmployeeController {
    @Autowired
    private EmployeeRepository employeeRepository;

    @GetMapping("/api/employees")
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @GetMapping("/api/employees/count")
    public long getEmployeeCount() {
        return employeeRepository.count();
    }

    @GetMapping("/api/employees/active")
    public long getActiveEmployeeCount() {
        return employeeRepository.countByDeleted(false);
    }

    @GetMapping("/api/employees/inactive")
    public long getInactiveEmployeeCount() {
        return employeeRepository.countByDeleted(true);
    }

    @PostMapping("/api/employees/add")
    public Employee addEmployee(EmployeeDto employee) {
        Employee newEmployee = new Employee();
        BeanUtils.copyProperties(employee, newEmployee);
        newEmployee.setDeleted(false); // 默认未删除
        return employeeRepository.save(newEmployee);
    }

    @PutMapping("/api/employees/update")
    public Employee updateEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }

    @PostMapping("/api/employees/delete")
    public void deleteEmployee(Integer id) {
        Employee employee = employeeRepository.findById(id).orElse(null);
        if (employee != null) {
            employee.setDeleted(true); // 逻辑删除
            employeeRepository.save(employee);
        }
    }
}
