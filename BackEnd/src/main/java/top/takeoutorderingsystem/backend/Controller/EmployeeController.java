package top.takeoutorderingsystem.backend.Controller;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import top.takeoutorderingsystem.backend.pojo.Employee;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;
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
    public ResponseMessage<Employee> updateEmployee(Employee employeeDto) {
        Employee existingEmployee = employeeRepository.findById(employeeDto.getId()).orElse(null);
        if (existingEmployee != null) {
            employeeRepository.save(employeeDto);
            return new ResponseMessage<>(200, "员工信息更新成功", existingEmployee);
        } else {
            return new ResponseMessage<>(404, "员工不存在", null);
        }
    }

    @PostMapping("/api/employees/delete")
    public void deleteEmployee(Integer id) {
        Employee employee = employeeRepository.findById(id).orElse(null);
        if (employee != null) {
            employee.setDeleted(true); // 逻辑删除
            employeeRepository.save(employee);
        }
    }

    @GetMapping("/api/employees/{id}")
    public ResponseMessage<Employee> getEmployeeById(Integer id) {
        Employee employee = employeeRepository.findById(id).orElse(null);
        if (employee != null) {
            return new ResponseMessage<>(200, "员工信息获取成功", employee);
        } else {
            return new ResponseMessage<>(404, "员工不存在", null);
        }
    }
}
