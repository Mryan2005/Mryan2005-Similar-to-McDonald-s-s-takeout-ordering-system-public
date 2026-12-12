package top.takeoutorderingsystem.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.pojo.AvatarAccessory;
import top.takeoutorderingsystem.backend.pojo.dto.AvatarAccessoryDTO;
import top.takeoutorderingsystem.backend.repository.AvatarAccessoryRepository;

import java.util.List;

@Service
public class AvatarAccessoryService implements IAvatarAccessoryService {

    @Autowired
    private AvatarAccessoryRepository repository;

    @Override
    public List<AvatarAccessory> getAllAvatarAccessories() {
        return repository.findAll();
    }

    @Override
    public AvatarAccessory getAvatarAccessoryById(Integer id) {
        return null;
    }

    @Override
    public AvatarAccessory createAvatarAccessory(AvatarAccessoryDTO dto) {
        return null;
    }

    @Override
    public AvatarAccessory updateAvatarAccessory(AvatarAccessoryDTO dto) {
        return null;
    }

    @Override
    public void deleteAvatarAccessory(Integer id) {

    }

    @Override
    public String getAvatarAccessoryPath(String avatarAccessoryName) {
        AvatarAccessory avatarAccessory = repository.findByAvatarAccessoryName(avatarAccessoryName);
        if (avatarAccessory != null) {
            return avatarAccessory.getAvatarAccessoryPath();
        } else {
            return null;
        }
    }
}