package top.takeoutorderingsystem.backend.exception;

public class UserHasAlreadyBeenDeleted extends RuntimeException {
    public UserHasAlreadyBeenDeleted(String message) {
        super(message);
    }
}
