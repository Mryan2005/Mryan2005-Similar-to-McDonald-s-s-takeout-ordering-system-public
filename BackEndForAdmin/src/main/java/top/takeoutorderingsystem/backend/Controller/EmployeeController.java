package top.takeoutorderingsystem.backend.Controller;

import top.takeoutorderingsystem.backend.util.PasswordHash;

import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import top.takeoutorderingsystem.backend.pojo.Employee;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;
import top.takeoutorderingsystem.backend.pojo.dto.EmployeeDto;
import top.takeoutorderingsystem.backend.repository.EmployeeRepository;

import java.time.LocalDateTime;
import java.util.List;

@RestController
public class EmployeeController {
    @Autowired
    private EmployeeRepository employeeRepository;

    @GetMapping("/api/employees")
    public ResponseMessage<List<Employee>> getAllEmployees() {
        return new ResponseMessage<>(200, "员工列表获取成功", employeeRepository.findAll());
    }

    @GetMapping("/api/employees/count")
    public ResponseMessage<Long> getEmployeeCount() {
        return new ResponseMessage<Long>(200, "员工总数获取成功", employeeRepository.count());
    }

    @GetMapping("/api/employees/active")
    public ResponseMessage<Long> getActiveEmployeeCount() {
        return new ResponseMessage<Long>(200, "在职员工数获取成功", employeeRepository.countByDeleted(false));
    }

    @GetMapping("/api/employees/inactive")
    public ResponseMessage<Long> getInactiveEmployeeCount() {
        return new ResponseMessage<>(200, "离职员工数获取成功", employeeRepository.countByDeleted(true));
    }

    private Employee find(int id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "员工不存在"));
    }

    private void checkFields(String name, String phone) {
        if (name == null || name.isBlank() || phone == null || phone.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请填写员工姓名和手机号");
        }
    }

    private void setPassword(Employee employee, String password) {
        if (password == null || password.isBlank() || password.length() < 6 || password.length() > 256) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请检查密码长度");
        }
        PasswordHash hash = PasswordHash.create(password);
        employee.setPassword(hash.value());
        employee.setPassSalt(hash.salt());
    }

    @PostMapping({"/api/employees/add", "/auth/employee/add"})
    public ResponseMessage<Employee> addEmployee(@RequestBody EmployeeDto input) {
        checkFields(input.getName(), input.getPhone());
        Employee employee = new Employee();
        BeanUtils.copyProperties(input, employee, "password", "createdAt", "deleted");
        employee.setCreatedAt(LocalDateTime.now().toString());
        employee.setDeleted(false);
        if (employee.getRegion() == null || employee.getRegion().isBlank()) employee.setRegion("CN");
        if (employee.getLanguage() == null || employee.getLanguage().isBlank()) employee.setLanguage("zh-CN");
        setPassword(employee, input.getPassword());
        return new ResponseMessage<>(200, "员工添加成功", employeeRepository.save(employee));
    }

    @PutMapping("/api/employees/update")
    public ResponseMessage<Employee> updateEmployee(@RequestBody Employee input,
                                                     @RequestAttribute("employee") Employee actor) {
        Employee existing = find(input.getId());
        checkFields(input.getName(), input.getPhone());
        if (actor.getId() == input.getId() && (!input.isAdmin() || input.getDeleted())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "不能删除自己或取消自己的管理权限");
        }
        if (input.getRegion() == null || input.getRegion().isBlank()) input.setRegion(existing.getRegion());
        if (input.getLanguage() == null || input.getLanguage().isBlank()) input.setLanguage(existing.getLanguage());
        BeanUtils.copyProperties(input, existing, "id", "createdAt", "password", "passSalt");
        return new ResponseMessage<>(200, "员工信息更新成功", employeeRepository.save(existing));
    }

    public record ResetRequest(@Positive int id, @NotBlank String password) {}

    @PutMapping("/api/employees/reset-password")
    public ResponseMessage<Void> reset(@Valid @RequestBody ResetRequest request) {
        Employee employee = find(request.id());
        if (employee.getDeleted()) throw new ResponseStatusException(HttpStatus.CONFLICT, "请先恢复员工");
        setPassword(employee, request.password());
        employeeRepository.save(employee);
        return new ResponseMessage<>(200, "密码已重置", null);
    }

    @PostMapping("/api/employees/delete")
    public ResponseMessage<Void> deleteEmployee(@RequestParam Integer id,
                                                  @RequestAttribute("employee") Employee actor) {
        if (actor.getId() == id) throw new ResponseStatusException(HttpStatus.CONFLICT, "不能删除自己");
        Employee employee = find(id);
        employee.setDeleted(true);
        employeeRepository.save(employee);
        return new ResponseMessage<>(200, "员工已删除", null);
    }

    @GetMapping("/api/employees/{id}")
    public ResponseMessage<Employee> getEmployeeById(@PathVariable Integer id) {
        return new ResponseMessage<>(200, "获取员工成功", find(id));
    }
}
