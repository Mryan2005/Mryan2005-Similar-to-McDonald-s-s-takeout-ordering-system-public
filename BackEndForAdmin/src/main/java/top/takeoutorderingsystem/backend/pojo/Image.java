package top.takeoutorderingsystem.backend.pojo;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "images")
@Data
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="image_id")
    private Integer id;

    @Column(name="image_name", nullable = false)
    private String name;

    @Column(name="image_url", nullable = false)
    private String imageUrl;

    @Column(name="image_description")
    private String description;
}