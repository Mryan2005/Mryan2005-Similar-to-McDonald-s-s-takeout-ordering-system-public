package top.takeoutorderingsystem.backend.service;


import top.takeoutorderingsystem.backend.pojo.AvatarAccessory;
import top.takeoutorderingsystem.backend.pojo.dto.AvatarAccessoryDTO;

import java.util.List;

public interface IAvatarAccessoryService {
    List<AvatarAccessory> getAllAvatarAccessories();
    AvatarAccessory getAvatarAccessoryById(Integer id);
    AvatarAccessory createAvatarAccessory(AvatarAccessoryDTO dto);
    AvatarAccessory updateAvatarAccessory(AvatarAccessoryDTO dto);
    void deleteAvatarAccessory(Integer id);
    String getAvatarAccessoryPath(String avatarAccessory);
}