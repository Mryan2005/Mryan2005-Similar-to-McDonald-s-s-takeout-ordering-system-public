package top.takeoutorderingsystem.backend.Initializer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import top.takeoutorderingsystem.backend.pojo.Combo;
import top.takeoutorderingsystem.backend.repository.ComboRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

@Component
public class ComboInitializer implements org.springframework.boot.CommandLineRunner {

    @Autowired
    private ComboRepository comboRepository;

    @Override
    public void run(String... args) {
        insertDefaultCombos();
    }

    @Transactional
    public void insertDefaultCombos() {
        createComboIfNotExists(1, "家庭套餐", "适合一家人享用", new BigDecimal("29.99"),
                Arrays.asList(0, 1, 2), true, "family_combo.png",
                LocalDateTime.of(2025, 6, 5, 12, 0, 0), null, true);

        createComboIfNotExists(2, "情侣套餐", "浪漫双人餐", new BigDecimal("19.99"),
                Arrays.asList(1, 3), true, "couple_combo.png",
                LocalDateTime.of(2025, 6, 6, 18, 30, 0), null, false);

        createComboIfNotExists(3, "学生套餐", "经济实惠", new BigDecimal("9.99"),
                Arrays.asList(2, 3), true, "student_combo.png",
                LocalDateTime.of(2025, 6, 7, 11, 45, 0), null, false);
    }

    @Transactional
    public void createComboIfNotExists(Integer id, String name, String description, BigDecimal price,
                                       java.util.List<Integer> items, Boolean isAvailable, String imageUrl,
                                       LocalDateTime createdAt, LocalDateTime updatedAt, Boolean isFeatured) {
        comboRepository.findById(id).ifPresentOrElse(
                existingCombo -> System.out.println("套餐 " + name + " 已存在，无需插入"),
                () -> {
                    Combo combo = new Combo(id, name, description, price, items, isAvailable, imageUrl, createdAt, updatedAt, isFeatured);
                    comboRepository.save(combo);
                    System.out.println("套餐 " + name + " 已插入");
                }
        );
    }
}