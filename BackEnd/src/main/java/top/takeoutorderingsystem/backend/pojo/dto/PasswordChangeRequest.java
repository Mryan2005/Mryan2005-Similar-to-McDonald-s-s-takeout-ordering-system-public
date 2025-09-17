package top.takeoutorderingsystem.backend.pojo.dto;

import lombok.Data;

@Data
public class PasswordChangeRequest {
    private String newPassword;
    private String oldPassword;
}
