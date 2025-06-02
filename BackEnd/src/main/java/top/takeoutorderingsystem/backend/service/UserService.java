package top.takeoutorderingsystem.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.exception.UserNotFound;
import top.takeoutorderingsystem.backend.exception.UsernameAlreadyExistsException;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;
import top.takeoutorderingsystem.backend.pojo.User;
import top.takeoutorderingsystem.backend.repository.UserRepo;

@Service
public class UserService implements IUserService {

    @Autowired
    UserRepo userRepo;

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
}
