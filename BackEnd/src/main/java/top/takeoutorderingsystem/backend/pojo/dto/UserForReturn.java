package top.takeoutorderingsystem.backend.pojo.dto;

import lombok.Data;

@Data
public class UserForReturn {
    private int id; // 用户的唯一标识符
    private String username; // 用户名
    private String phone;   // 手机号码，唯一标识
    private boolean deleted; // 是否被删除
    private String createdAt; // 用户创建时间
    private String language;
    private String region;
}
