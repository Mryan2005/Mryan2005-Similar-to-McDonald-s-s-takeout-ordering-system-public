package top.takeoutorderingsystem.backend.service;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.pojo.Image;
import top.takeoutorderingsystem.backend.pojo.dto.ImageDto;
import top.takeoutorderingsystem.backend.repository.ImageRepository;

import java.util.List;
import java.util.Optional;

@Service
public class ImageService implements IImageService {

    @Autowired
    private ImageRepository imageRepository;

    public List<Image> getAllImages() {
        return imageRepository.findAll();
    }

    public Optional<Image> getImageById(Integer id) {
        return imageRepository.findById(id);
    }

    public Image createImage(ImageDto image) {
        Image imageEntity = new Image();
        BeanUtils.copyProperties(image, imageEntity);
        return imageRepository.save(imageEntity);
    }

    public Image updateImage(Integer id, Image image) {
        Optional<Image> existingImage = imageRepository.findById(id);
        if (existingImage.isPresent()) {
            image.setId(id);
            return imageRepository.save(image);
        } else {
            return null;
        }
    }

    public void deleteImage(Integer id) {
        imageRepository.deleteById(id);
    }

    @Override
    public Image getImageByName(String name) {
        return imageRepository.findByName(name);
    }
}