package top.takeoutorderingsystem.backend.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserDtoForLogin {
    private String username; // 用户名

    @NotBlank
    @Size(max = 256)
    private String password; // 密码

    private String phone;   // 手机号码，唯一标识
    private boolean plainPassword;
}
