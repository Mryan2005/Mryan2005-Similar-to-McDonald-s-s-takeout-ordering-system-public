package top.takeoutorderingsystem.backend.Controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import top.takeoutorderingsystem.backend.pojo.Employee;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;
import top.takeoutorderingsystem.backend.pojo.dto.LoginDto;
import top.takeoutorderingsystem.backend.service.IEmployeeService;
import top.takeoutorderingsystem.backend.util.JwtUtil;
import top.takeoutorderingsystem.backend.util.PasswordHash;

@RestController
@RequestMapping("/auth/employee")
public class FrontDeskLoginController {
    @Autowired private IEmployeeService employees;
    @Autowired private JwtUtil jwt;

    @PostMapping("/login")
    public ResponseMessage<?> login(@RequestBody LoginDto form) {
        Employee employee = employees.getEmployeeById(form.getId());
        if (employee == null || employee.getDeleted()
                || !PasswordHash.matches(form.getPassword(), employee.getPassword(), employee.getPassSalt())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "工号或密码错误");
        }
        if (PasswordHash.legacy(employee.getPassword())) {
            PasswordHash hash = PasswordHash.create(form.getPassword());
            employee.setPassword(hash.value());
            employee.setPassSalt(hash.salt());
            employees.updateEmployee(employee);
        }
        return issue(employee);
    }

    private ResponseMessage<?> issue(Employee employee) {
        return new ResponseMessage<>(200, "成功", Map.of("employee", employee,
                "token", jwt.generateEmployeeToken(employee), "expiration", jwt.getExpiration()));
    }

    public record Preferences(
            @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max = 32) String language,
            @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max = 32) String region) {}

    @PutMapping("/preferences")
    public ResponseMessage<Employee> preferences(@RequestAttribute("employee") Employee employee,
                                                  @jakarta.validation.Valid @RequestBody Preferences form) {
        employee.setLanguage(form.language());
        employee.setRegion(form.region());
        return new ResponseMessage<>(200, "偏好已保存", employees.updateEmployee(employee));
    }

    @PostMapping("/validate-token")
    public ResponseMessage<?> validate(@RequestAttribute("employee") Employee employee) {
        return new ResponseMessage<>(200, "登录有效", Map.of("UserClass", employee));
    }

    @RequestMapping(path = "/refreshToken", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseMessage<?> refresh(@RequestAttribute("employee") Employee employee) {
        return issue(employee);
    }
}
