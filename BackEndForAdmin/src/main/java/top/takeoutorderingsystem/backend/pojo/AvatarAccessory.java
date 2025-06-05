package top.takeoutorderingsystem.backend.pojo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Table(name = "Avatar_Accessory")
@Entity
@Data
public class AvatarAccessory {

    @Id
    @NotEmpty
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AvatarAccessoryId", nullable = false)
    private Integer avatarAccessoryId;

    @Column(name = "AvatarAccessoryName", columnDefinition = "NVARCHAR(MAX)")
    private String avatarAccessoryName;

    @Column(name = "AvatarAccessoryPath", columnDefinition = "NVARCHAR(MAX)")
    private String avatarAccessoryPath;
}
