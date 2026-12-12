package top.takeoutorderingsystem.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import top.takeoutorderingsystem.backend.pojo.Image;

@Repository
public interface ImageRepository extends JpaRepository<Image, Integer> {
    Image findByName(String name);
}