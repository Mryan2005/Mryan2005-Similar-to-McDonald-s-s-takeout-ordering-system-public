package top.takeoutorderingsystem.backend.exception;

public class OrderConflict extends RuntimeException {
    public OrderConflict(String message) {
        super(message);
    }
}
