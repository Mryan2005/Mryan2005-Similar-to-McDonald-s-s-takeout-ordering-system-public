package top.takeoutorderingsystem.backend.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.mryan2005.simplifiedjava.Hash;
import top.mryan2005.simplifiedjava.MD5;
import top.takeoutorderingsystem.backend.exception.UserNotFound;
import top.takeoutorderingsystem.backend.exception.UsernameAlreadyExistsException;
import top.takeoutorderingsystem.backend.pojo.Order;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;
import top.takeoutorderingsystem.backend.pojo.User;
import top.takeoutorderingsystem.backend.repository.OrderRepository;
import top.takeoutorderingsystem.backend.repository.UserRepo;

import java.util.Date;
import java.util.List;
import java.util.Optional;


@Service
public class UserService implements IUserService {

    @Autowired
    UserRepo userRepo;

    @Autowired
    private OrderRepository orderRepo;

    @Override
    public ResponseMessage<User> add(User user) {
        User existingUser = userRepo.findByUsername(user.getUsername());
        if (existingUser != null) {
            throw new UsernameAlreadyExistsException("用户名已存在");
        }
        return new ResponseMessage<>(200, "注册成功", userRepo.save(user));
    }

    @Override
    public User find(String username) {
        User user = userRepo.findByUsername(username);
        if (user == null) {
            throw new UserNotFound("用户不存在");
        }
        return user;
    }

    @Override
    public User getUserInfo(Integer uid) {
        User user = userRepo.findById(uid); // 使用现有的 find 方法获取用户
        User userInfo = new User();
        userInfo.setId(user.getId()); // 假设用户 ID 是 Long 类型
        userInfo.setName(user.getName());
        userInfo.setPhone(user.getPhone());
        //userInfo.setPoints(user.getPoints());
        //userInfo.setCoupons(user.getCoupons());
        //userInfo.setGiftCards(user.getGiftCards());
        return userInfo;
    }

    @Transactional
    public void softDeleteByUsername(String username) {
        Optional<User> userOptional = Optional.ofNullable(userRepo.findByUsername(username));
        User user = userOptional.orElseThrow(() -> new RuntimeException("用户不存在"));

        if (user.getDeleted() == 1) {
            throw new RuntimeException("账号已处于删除状态");
        }

        user.setDeleted(1);
        userRepo.save(user);
    }

    @Override
    public List<Order> getUserOrders(Integer uid) {
        return orderRepo.findByUserId(uid);
    }

    @Override
    public User findByPhone(String phone) {
        User user = userRepo.findByPhone(phone);
        if (user == null) {
            throw new UserNotFound("用户不存在");
        }
        return user;
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        // 1. 查找用户
        Optional<User> userOptional = Optional.ofNullable(userRepo.findByUsername(username));
        User user = userOptional.orElseThrow(() -> new RuntimeException("用户不存在"));
        System.out.println("1");

        MD5 md5 = new MD5();
        Hash newHash = md5.generateMd5HashPlusSalt(newPassword);
        System.out.println("3");

        // 4. 更新用户信息
        user.setPassword(newHash.hash);
        user.setPassSalt(newHash.salt);
        user.setUpdatedAt(new Date());
        System.out.println("4");

        userRepo.save(user);
    }
}
