package top.takeoutorderingsystem.backend.Initializer;

import top.takeoutorderingsystem.backend.util.PasswordHash;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import top.takeoutorderingsystem.backend.pojo.Employee;
import top.takeoutorderingsystem.backend.repository.EmployeeRepository;

import jakarta.annotation.PostConstruct;

@Component
public class AdminInitializer {
    @org.springframework.beans.factory.annotation.Value("${INITIAL_ADMIN_PHONE:}")
    private String initialPhone;

    @org.springframework.beans.factory.annotation.Value("${INITIAL_ADMIN_PASSWORD:}")
    private String initialPassword;


    @Autowired
    private EmployeeRepository employeeRepository;

    @PostConstruct
    public void insertDefaultAdmin() {
        if (employeeRepository.count() == 0) {
            Employee admin = new Employee();
            admin.setName("管理员");
            if (initialPhone.isBlank()) throw new IllegalStateException("Set INITIAL_ADMIN_PHONE");
            admin.setPhone(initialPhone);
            String password = initialPassword;
            if (password.isBlank()) throw new IllegalStateException("Set INITIAL_ADMIN_PASSWORD");
            // The employee client sends a pre-hashed password.
            PasswordHash hash = PasswordHash.create(new top.mryan2005.simplifiedjava.MD5().generateMd5Hash(password).hash);
            admin.setPassword(hash.value());
            admin.setPassSalt(hash.salt());
            admin.setAdmin(true);
            admin.setDeleted(false);
            admin.setCreatedAt(String.valueOf(System.currentTimeMillis()));
            admin.setLanguage("zh-CN");
            admin.setRegion("CN"); // 默认地区为中国
            employeeRepository.save(admin);
            System.out.println("默认管理员已插入");
        } else {
            System.out.println("管理员已存在，无需插入");
        }
    }
}