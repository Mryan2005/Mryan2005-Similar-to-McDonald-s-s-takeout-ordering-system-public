package top.takeoutorderingsystem.backend.pojo.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ComboDto {
    private Integer id;
    private String name;
    private String description;
    private BigDecimal price;
    private List<String> items;
    private Boolean isAvailable;
    private String imageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isFeatured;
}
