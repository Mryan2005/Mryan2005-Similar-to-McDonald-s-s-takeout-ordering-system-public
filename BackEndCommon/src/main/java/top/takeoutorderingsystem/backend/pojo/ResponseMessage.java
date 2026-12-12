package top.takeoutorderingsystem.backend.pojo;

public record ResponseMessage<T>(Integer code, String message, T data) {
    public static <T> ResponseMessage<T> success(T data) {
        return new ResponseMessage<>(200, "success!", data);
    }
}
