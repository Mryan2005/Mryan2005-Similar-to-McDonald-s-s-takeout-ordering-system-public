package top.takeoutorderingsystem.backend.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserDto {
    @NotNull
    private String username; // 用户名

    @NotNull
    private String password; // 密码

    @NotNull
    private String phone;   // 手机号码，唯一标识
}
