package top.takeoutorderingsystem.backend.pojo;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "Combo")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Combo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // 套餐的唯一标识符

    @Column(name = "name", nullable = false)
    private String name; // 套餐名称

    @Column(name = "description")
    private String description; // 套餐描述

    @Column(name = "price", nullable = false)
    private BigDecimal price; // 套餐价格

    @Column(name = "items")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private String legacyItems;

    @ElementCollection
    @CollectionTable(name = "ComboItems")
    private List<String> items;

    public List<String> getItems() {
        if ((items == null || items.isEmpty()) && legacyItems != null && !legacyItems.isBlank()) {
            return java.util.Arrays.stream(legacyItems.split(",")).map(String::trim).toList();
        }
        return items == null ? List.of() : items;
    }

    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable; // 套餐是否可用（是否在菜单上显示）

    @Column(name = "image_url")
    private String imageUrl; // 套餐图片URL，可选属性

    @Column(name = "createdAt")
    private LocalDateTime createdAt; // 套餐创建时间

    @Column(name = "updatedAt")
    private LocalDateTime updatedAt; // 最后更新时间，可选属性

    @Column(name = "is_featured")
    private Boolean isFeatured; // 是否为特色套餐
}