package top.takeoutorderingsystem.backend.service;

import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;
import top.takeoutorderingsystem.backend.pojo.User;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;


public interface IUserService {
    // 定义用户服务相关的方法
    // 例如：注册、登录、获取用户信息等
    ResponseMessage<User> add(User user);
    User find(String username);
    User getUserInfo(Integer uid);
    List<Order> getUserOrders(Integer uid);

    User findByPhone(String phone);
    void changePassword(User user);
}
