package top.takeoutorderingsystem.backend.pojo;

import lombok.Data;
import org.springframework.http.HttpStatus;

/**
 * HTTP 反馈信息类
 * @param <T>
 */
@Data
public class ResponseMessage<T> {
    private Integer code;
    private String message;
    private T data;

    public ResponseMessage(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // 200
    public static <T> ResponseMessage success(T data) {
        return new ResponseMessage(HttpStatus.OK.value(), "success!", data);
    }

    public static <T> ResponseMessage success() {
        return new ResponseMessage(HttpStatus.OK.value(), "success!", null);
    }

    // 500
    public static <T> ResponseMessage error(T data) {
        return new ResponseMessage(HttpStatus.INTERNAL_SERVER_ERROR.value(), "error!", data);
    }
}
