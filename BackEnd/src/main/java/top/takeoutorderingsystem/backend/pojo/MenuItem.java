package top.takeoutorderingsystem.backend.pojo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class MenuItem {
    private int id; // 菜品项的唯一标识符
    private String name; // 菜品项的名称
    private String description; // 菜品项的描述
    private double price; // 菜品项的价格
    private String category; // 菜品项所属的类别（如：主菜、饮料、甜点等）
    private boolean isAvailable; // 菜品项是否可用（是否在菜品上显示）
    private String imageUrl; // 菜品项的图片URL，可选属性
    private Date createdAt; // 菜品项的创建时间
    private Date updatedAt; // 菜品项的最后更新时间，可选属性
    private boolean isFeatured; // 菜品项是否为特色菜，可选属性
    private List<String> ingredients; // 菜品项的成分列表，可选属性
    private Integer count; // 菜品项的数量，可选属性
}