package top.takeoutorderingsystem.backend.Initializer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import top.mryan2005.simplifiedjava.Hash;
import top.mryan2005.simplifiedjava.MD5;
import top.takeoutorderingsystem.backend.pojo.Employee;
import top.takeoutorderingsystem.backend.repository.EmployeeRepository;

import javax.annotation.PostConstruct;

@Component
public class AdminInitializer {

    @Autowired
    private EmployeeRepository employeeRepository;

    @PostConstruct
    public void insertDefaultAdmin() {
        int adminId = 1; 
        if (!employeeRepository.existsById(adminId)) {
            Employee admin = new Employee();
            admin.setName("管理员");
            admin.setPhone(System.getenv("INITIAL_ADMIN_PHONE"));
            MD5 md5 = new MD5();
            Hash hash = new Hash();
            hash = md5.generateMd5Hash(java.util.Objects.requireNonNull(System.getenv("INITIAL_ADMIN_PASSWORD"), "Set INITIAL_ADMIN_PASSWORD"));
            hash = md5.generateMd5HashPlusSalt(hash.hash); // 默认密码
            admin.setPassword(hash.hash); // 默认密码
            admin.setPassSalt(hash.salt); // 默认密码盐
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