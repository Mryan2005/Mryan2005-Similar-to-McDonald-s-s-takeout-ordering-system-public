package top.takeoutorderingsystem.backend.pojo;

import lombok.Data;

import java.util.List;

@Data
public class OrderAndItsItem {
    private Order order;
    private List<MenuItem> items;
}
