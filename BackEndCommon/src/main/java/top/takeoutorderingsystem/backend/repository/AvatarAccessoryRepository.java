package top.takeoutorderingsystem.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import top.takeoutorderingsystem.backend.pojo.AvatarAccessory;


public interface AvatarAccessoryRepository extends JpaRepository<AvatarAccessory, Integer> {
    AvatarAccessory findByAvatarAccessoryName(String avatarAccessoryName);
}