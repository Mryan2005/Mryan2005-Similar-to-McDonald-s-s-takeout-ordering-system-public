package top.takeoutorderingsystem.backend.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import top.mryan2005.simplifiedjava.Hash;
import top.mryan2005.simplifiedjava.MD5;
import top.takeoutorderingsystem.backend.pojo.Employee;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;
import top.takeoutorderingsystem.backend.repository.EmployeeRepository;
import top.takeoutorderingsystem.backend.util.EmployeeJwtUtil;
import top.takeoutorderingsystem.backend.util.JwtUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static java.lang.Integer.parseInt;

@RestController
public class EmployeeLoginController {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmployeeJwtUtil employeeJwtUtil;

    @PostMapping("/auth/employee/login")
    public ResponseMessage<?> login(@RequestBody Map<String, String> requestBody) {
        int Id = parseInt(requestBody.get("id"));
        String password = requestBody.get("password");

        if (password == null || password.isEmpty() || Id < 0) {
            return new ResponseMessage<>(400, "工号或密码不能为空", null);
        }

        MD5 md5 = new MD5();
        Optional<Employee> employee = employeeRepository.findById(Id);

        if (!employee.isPresent()) {
            return new ResponseMessage<>(404, "员工不存在", null);
        }
        Employee employeeTmp = employee.get();
        if (employeeTmp.getDeleted()) {
            return new ResponseMessage<>(403, "员工已被删除", null);
        }
        // 使用 MD5 校验密码
        Hash hash = md5.generateMd5Hash(password + employeeTmp.getPassSalt());
        if (employee == null || !employeeTmp.getPassword().equals(hash.hash)) {
            return new ResponseMessage<>(401, "员工或密码错误", null);
        }

        String token = employeeJwtUtil.generateEmployeeToken(employeeTmp);
        Map<String, Object> data = new HashMap<>();
        data.put("employee", employee);
        data.put("token", token);
        data.put("expiration", employeeJwtUtil.getEXPIRATION());

        return new ResponseMessage<>(200, "登录成功", data);
    }

    @PostMapping("/auth/employee/validate-token")
    public ResponseMessage<?> validateToken(@RequestBody Map<String, String> requestBody) {
        String token = requestBody.get("token");

        if (token == null || token.isEmpty()) {
            return new ResponseMessage<>(400, "Token不能为空", null);
        }

        try {
            String employeeId = employeeJwtUtil.getEmployeeId(token);
            if (employeeId == null || employeeId.isEmpty()) {
                return new ResponseMessage<>(401, "无效的Token", null);
            }

            Optional<Employee> employee = employeeRepository.findById(Integer.parseInt(employeeId));
            if (!employee.isPresent() || employee.get().getDeleted()) {
                return new ResponseMessage<>(404, "员工不存在或已被删除", null);
            }

            if (!employeeJwtUtil.validateEmployeeToken(token)) {
                return new ResponseMessage<>(401, "Token验证失败", null);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("employeeId", employeeId);
            data.put("valid", true);
            return new ResponseMessage<>(200, "Token验证成功", data);
        } catch (Exception e) {
            return new ResponseMessage<>(500, "验证过程中发生错误", null);
        }
    }

    @PostMapping("/api/auth/refresh-token")
    public ResponseMessage<String> refreshToken(String token) {
        if (!employeeJwtUtil.validateEmployeeToken(token)) {
            return new ResponseMessage<>(401, "无效的Token，无法刷新", null);
        }

        String employeeId = employeeJwtUtil.getEmployeeId(token);
        Optional<Employee> employee = employeeRepository.findById(Integer.parseInt(employeeId));

        if (!employee.isPresent() || employee.get().getDeleted()) {
            return new ResponseMessage<>(404, "员工不存在或已被删除", null);
        }

        String newAccessToken = employeeJwtUtil.generateEmployeeToken(employee.get());
        return new ResponseMessage<>(200, "令牌刷新成功", newAccessToken);
    }
}