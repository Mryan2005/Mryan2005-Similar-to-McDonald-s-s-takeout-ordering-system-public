package top.takeoutorderingsystem.backend.Controller;

import top.takeoutorderingsystem.backend.util.PasswordHash;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import top.takeoutorderingsystem.backend.exception.PasswordErrorException;
import top.takeoutorderingsystem.backend.exception.UserHasAlreadyBeenDeleted;
import top.takeoutorderingsystem.backend.exception.UserNotFound;
import top.takeoutorderingsystem.backend.pojo.Employee;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;
import top.takeoutorderingsystem.backend.pojo.User;
import top.takeoutorderingsystem.backend.pojo.dto.*;
import top.takeoutorderingsystem.backend.service.IEmployeeService;
import top.takeoutorderingsystem.backend.service.IUserService;
import top.takeoutorderingsystem.backend.util.JwtUtil;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
public class FrontDeskLoginController {
    @Autowired
    IEmployeeService employeeService;

    @Autowired
    JwtUtil jwtUtil;

    @PostMapping("/auth/employee/add")
    public ResponseMessage<Employee> register(@Validated @RequestBody EmployeeDto employeeDto) {
        Employee employee = new Employee();
        return new ResponseMessage<>(200, "注册成功", employee);
    }

    @PostMapping("/auth/employee/login")
    public ResponseMessage<?> login(@Validated @RequestBody LoginDto loginDto) {
        int id = loginDto.getId();
        String password = loginDto.getPassword();

        if (password == null || password.isEmpty() || id < 0) {
            return new ResponseMessage<>(400, "工号或密码不能为空", null);
        }

        Employee employee = employeeService.getEmployeeById(id);
        if (employee == null) {
            throw new UserNotFound("员工不存在");
        } else if (employee.getDeleted()) {
            throw new UserHasAlreadyBeenDeleted("员工已被删除");
        }

        if (!PasswordHash.matches(password, employee.getPassword(), employee.getPassSalt())) {
           throw new PasswordErrorException("密码错误");
        }
        if (PasswordHash.legacy(employee.getPassword())) {
            PasswordHash upgraded = PasswordHash.create(password);
            employee.setPassword(upgraded.value());
            employee.setPassSalt(upgraded.salt());
            employeeService.updateEmployee(employee);
        }
        String token = jwtUtil.generateEmployeeToken(employee);
        EmployeeLoginSuccessReturnDto employeeLoginSuccessReturnDto = new EmployeeLoginSuccessReturnDto();
        BeanUtils.copyProperties(employee, employeeLoginSuccessReturnDto);
        Map<String, Object> data = new HashMap<>();
        data.put("employee", employeeLoginSuccessReturnDto);
        data.put("token", token);
        data.put("expiration", jwtUtil.getEXPIRATION());
        return new ResponseMessage<>(200, "登录成功", data);
    }

    @PostMapping("/auth/employee/validate-token")
    public ResponseMessage<?> validateToken(@RequestHeader("Authorization") String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return new ResponseMessage<>(401, "Authorization头无效或缺失", null);
        }
        String token = authorizationHeader.substring(7); // 去掉 "Bearer " 前缀
        if (token.isEmpty()) {
            return new ResponseMessage<>(401, "Token不能为空", null);
        }
        String id12 = jwtUtil.getId(token);
        if (id12 == null) {
            return new ResponseMessage<>(401, "无效的Token", null);
        } else if (!JwtUtil.validateToken(token)) {
            return new ResponseMessage<>(401, "Token验证失败", null);
        }
        int id;
        try {
            id = Integer.parseInt(id12);
        } catch (NumberFormatException e) {
            return new ResponseMessage<>(401, "Token中的用户名格式错误", null);
        }
        Employee employee = employeeService.getEmployeeById(id);
        if (employee == null) {
            throw new UserNotFound("用户不存在");
        }
        EmployeeForReturn employeeForReturn = new EmployeeForReturn();
        BeanUtils.copyProperties(employee, employeeForReturn);
        Map<String, Object> data = new HashMap<>();
        data.put("UserClass", employeeForReturn);
        return new ResponseMessage<>(200, "Token有效", data);
    }

    @GetMapping("/auth/employee/refreshToken")
    public ResponseMessage<?> refreshToken(@RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        if (token == null || token.isEmpty()) {
            return new ResponseMessage<>(401, "Token不能为空", null);
        }
        int id = jwtUtil.getEmployeeId(token);
        Employee employee = employeeService.getEmployeeById(id);
        if (id == -1) {
            return new ResponseMessage<>(401, "无效的Token", null);
        } else if (!jwtUtil.validateToken(token)) {
            return new ResponseMessage<>(401, "Token验证失败", null);
        } else if (employee == null) {
            throw new UserNotFound("用户不存在");
        }
        String newToken = jwtUtil.generateEmployeeToken(employee);
        Map<String, Object> data = new HashMap<>();
        data.put("token", newToken);
        data.put("expiration", jwtUtil.getEXPIRATION());
        data.put("employee", employee);
        return new ResponseMessage<>(200, "Token刷新成功", data);
    }
}
