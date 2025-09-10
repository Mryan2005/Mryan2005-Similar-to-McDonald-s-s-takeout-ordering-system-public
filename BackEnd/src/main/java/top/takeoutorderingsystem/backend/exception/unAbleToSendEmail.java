package top.takeoutorderingsystem.backend.exception;

public class unAbleToSendEmail extends RuntimeException {
    public unAbleToSendEmail(String message) {
        super(message);
    }
}
