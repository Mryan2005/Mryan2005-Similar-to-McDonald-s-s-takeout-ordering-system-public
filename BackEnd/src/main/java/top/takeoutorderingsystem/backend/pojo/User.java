package top.takeoutorderingsystem.backend.pojo;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.ToString;
import lombok.Data;

import java.util.Date;

@Data
@Table(name = "user")
@Entity
public class User {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id; // 用户的唯一标识符

    @Column(name = "username", nullable = false, unique = true)
    private String username; // 用户名

    @Column(name = "name", nullable = false)
    private String name; // 用户的昵称

    @Column(name = "password", nullable = false)
    @ToString.Exclude
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password; // 密码

    @Column(name = "phone", nullable = false, unique = true)
    private String phone; // 手机号码，唯一标识

    @Column(name = "email", nullable = true, unique = true)
    private String email; // 电子邮件地址

    @Column(name = "level", nullable = true)
    private int level; // 会员等级

    @Column(name = "created_at", nullable = false)
    private Date createdAt; // 用户创建时间

    @Column(name = "updated_at", nullable = true)
    private Date updatedAt; // 用户信息最后更新时间，可选属性

    @Column(name = "pass_salt", nullable = false)
    @ToString.Exclude
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String passSalt; // 密码盐，用于加密密码的安全性增强

    @Column(name = "deleted", nullable = false, columnDefinition = "tinyint(1) default 0")
    private Integer deleted = 0;// 是否被删除
}
