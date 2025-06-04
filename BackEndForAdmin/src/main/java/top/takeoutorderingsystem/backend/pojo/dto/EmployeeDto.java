package top.takeoutorderingsystem.backend.pojo.dto;

import lombok.Data;

@Data
public class EmployeeDto {
    private int id; // 员工的唯一标识符
    private String name; // 员工姓名
    private String password; // 员工密码
    private String phone; // 员工手机号码
    private boolean isAdmin; // 是否为管理员
    private boolean deleted; // 是否被删除
    private String createdAt; // 员工创建时间
    private String language;
    private String region;
}