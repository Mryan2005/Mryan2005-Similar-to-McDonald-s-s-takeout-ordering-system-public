package top.takeoutorderingsystem.backend.pojo.dto;

import lombok.Data;

@Data
public class OrderForPay {
    private int orderId;
    private int uid;
    private String paymentMethod;
}
