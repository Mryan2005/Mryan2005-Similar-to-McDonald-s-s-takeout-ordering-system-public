package top.takeoutorderingsystem.backend.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import top.takeoutorderingsystem.backend.pojo.ResponseMessage;

@RestControllerAdvice
public class GlobalExceptionHandlerAdvice {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ResponseMessage<Void>> status(ResponseStatusException e) {
        int code = e.getStatusCode().value();
        return ResponseEntity.status(code).body(new ResponseMessage<>(code,
                e.getReason() == null ? "请求未完成" : e.getReason(), null));
    }

    @ExceptionHandler({UsernameAlreadyExistsException.class, DataIntegrityViolationException.class})
    public ResponseEntity<ResponseMessage<Void>> conflict() {
        return ResponseEntity.status(409).body(new ResponseMessage<>(409, "数据冲突，请检查账号或联系方式是否已登记", null));
    }

    @ExceptionHandler(OrderConflict.class)
    public ResponseEntity<ResponseMessage<Void>> orderConflict(OrderConflict error) {
        return ResponseEntity.status(409).body(new ResponseMessage<>(409, error.getMessage(), null));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseMessage<Void>> invalid() {
        return ResponseEntity.badRequest().body(new ResponseMessage<>(400, "请检查输入格式", null));
    }

    @ExceptionHandler(UserNotFound.class)
    public ResponseEntity<ResponseMessage<Void>> missing() {
        return ResponseEntity.status(404).body(new ResponseMessage<>(404, "账号不存在", null));
    }
}
