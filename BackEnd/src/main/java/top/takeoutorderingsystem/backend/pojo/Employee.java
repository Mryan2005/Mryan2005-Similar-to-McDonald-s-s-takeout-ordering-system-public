package top.takeoutorderingsystem.backend.pojo;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.ToString;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;


@Table(name = "Employee")
@Entity
@Data
public class Employee {

    @Id
    @jakarta.persistence.GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private int id; // 员工的唯一标识符

    @Column(name = "name", nullable = false)
    private String name; // 员工姓名

    @Column(name = "phone", nullable = false, unique = true)
    private String phone; // 员工手机号码，唯一标识

    @Column(name = "password", nullable = false)
    @ToString.Exclude
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password; // 员工密码

    @Column(name = "is_admin", nullable = false)
    private boolean isAdmin; // 是否为管理员，true表示是管理员，false表示普通员工

    @Column(name = "pass_salt", nullable = false)
    @ToString.Exclude
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String passSalt; // 密码盐，用于加密密码的安全性增强

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted; // 是否被删除，true表示已删除，false表示未删除

    @Column(name = "created_at", nullable = false)
    private String createdAt; // 员工创建时间，格式为字符串（如 "2023-10-01 12:00:00"）

    @Column(name = "language", nullable = false)
    private String language; // 员工使用的语言，默认为 "zh-CN"（简体中文），可选其他语言如 "en-US"（英语）等

    @Column(name = "region", nullable = false)
    private String region; // 员工的来源，默认为 "takeout-ordering-system"，可用于标识员工的注册来源或平台

    public boolean getDeleted() {
        return deleted;
    }
}
