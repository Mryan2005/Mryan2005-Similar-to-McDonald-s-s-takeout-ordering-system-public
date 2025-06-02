package top.takeoutorderingsystem.backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;

@RestControllerAdvice       // 作为异常处理类
public class GlobalExceptionHandlerAdvice {
    Logger log = LoggerFactory.getLogger(GlobalExceptionHandlerAdvice.class);

    @ExceptionHandler({UsernameAlreadyExistsException.class, UserNotFound.class})
    public ResponseMessage handleUsernameAlreadyExistsException(UsernameAlreadyExistsException e, HttpServletRequest request, HttpServletResponse response) {
        log.error("用户名已存在：", e);
        return new ResponseMessage(9394, "error", "用户名已存在");
    }

    @ExceptionHandler({Exception.class})     // 设定什么异常统一处理
    public ResponseMessage handleException(Exception e, HttpServletRequest request, HttpServletResponse response) {
        log.error("统一异常处理：", e);
        return new ResponseMessage(500, "error", "统一异常处理");
    }
}
