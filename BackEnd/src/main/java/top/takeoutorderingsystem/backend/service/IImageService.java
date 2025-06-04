package top.takeoutorderingsystem.backend.service;


import top.takeoutorderingsystem.backend.pojo.Image;
import top.takeoutorderingsystem.backend.pojo.dto.ImageDto;

import java.util.List;
import java.util.Optional;

public interface IImageService {
    List<Image> getAllImages();
    Optional<Image> getImageById(Integer id);
    Image createImage(ImageDto image);
    Image updateImage(Integer id, Image image);
    void deleteImage(Integer id);
    Image getImageByName(String name);
}