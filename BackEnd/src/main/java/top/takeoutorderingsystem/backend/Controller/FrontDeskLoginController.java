package top.takeoutorderingsystem.backend.Controller;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import top.mryan2005.simplifiedjava.Hash;
import top.mryan2005.simplifiedjava.MD5;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;
import top.takeoutorderingsystem.backend.pojo.User;
import top.takeoutorderingsystem.backend.pojo.dto.UserDto;
import top.takeoutorderingsystem.backend.service.IUserService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@RestController
public class FrontDeskLoginController {
    @Autowired
    IUserService userService;

    @PostMapping("/auth/register")
    public ResponseMessage<User> register(@Validated @RequestBody UserDto userDto) {
        User userNew = new User();
        MD5 Md5 = new MD5();
        Hash hash1 = Md5.generateMd5HashPlusSalt(userDto.getPassword());
        BeanUtils.copyProperties(userDto, userNew);
        userNew.setPassSalt(hash1.salt);
        userNew.setPassword(hash1.hash);
        userNew.setCreatedAt(Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        userNew.setName(userDto.getUsername());
        return userService.add(userNew);
    }
}
