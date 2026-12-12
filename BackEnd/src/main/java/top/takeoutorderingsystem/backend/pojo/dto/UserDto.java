package top.takeoutorderingsystem.backend.pojo.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UserDto {
    @NotBlank
    private String username; // 用户名

    @NotBlank
    @Size(min = 6, max = 256)
    private String password; // 密码

    @NotBlank
    private String phone;   // 手机号码，唯一标识

    @Email
    @Size(max = 254)
    private String email;
    private boolean plainPassword;
}
