package top.takeoutorderingsystem.backend.Controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import top.takeoutorderingsystem.backend.pojo.*;
import top.takeoutorderingsystem.backend.pojo.dto.PasswordChangeRequest;
import top.takeoutorderingsystem.backend.service.UserService;
import top.takeoutorderingsystem.backend.util.PasswordHash;

@RestController
@RequestMapping("/user")
public class UserInfoController {
    @Autowired private UserService users;

    @GetMapping("/info")
    public ResponseMessage<User> getUserInfo(@RequestAttribute("customer") User user) {
        return new ResponseMessage<>(200, "获取用户信息成功", user);
    }

    @PutMapping("/delete")
    public ResponseMessage<Void> softDeleteUser(@RequestAttribute("customer") User user) {
        users.softDeleteByUsername(user.getUsername());
        return new ResponseMessage<>(200, "账号已注销", null);
    }

    @PutMapping("/change-password")
    public ResponseMessage<Void> changePassword(@RequestAttribute("customer") User user,
                                                 @RequestBody PasswordChangeRequest request) {
        String password = request.getNewPassword();
        if (password == null || password.isBlank() || password.length() < 6 || password.length() > 256) {
            return new ResponseMessage<>(400, "请检查新密码长度", null);
        }
        if (!PasswordHash.matches(request.getOldPassword(), user.getPassword(), user.getPassSalt())) {
            return new ResponseMessage<>(403, "原密码错误", null);
        }
        PasswordHash hash = PasswordHash.create(password);
        user.setPassword(hash.value());
        user.setPassSalt(hash.salt());
        users.changePassword(user);
        return new ResponseMessage<>(200, "密码修改成功，请重新登录", null);
    }

    @GetMapping("/order/select")
    public ResponseMessage<List<Order>> getUserOrders(@RequestAttribute("customerId") Integer uid) {
        return new ResponseMessage<>(200, "查询成功", users.getUserOrders(uid));
    }
}
