package top.takeoutorderingsystem.backend.service;
// ... imports
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.pojo.Combo;
import top.takeoutorderingsystem.backend.repository.ComboRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ComboService {
    @Autowired
    private ComboRepository comboRepository;

    @Value("${app.base-url:http://localhost:8081}") // 和MenuService一样
    private String baseUrl;

    public List<Combo> getAllAvailableCombos() {
        List<Combo> combos = comboRepository.findAllByIsAvailable(true);
        return combos.stream().peek(combo -> {
            if (combo.getImageUrl() != null && !combo.getImageUrl().startsWith("http") && !combo.getImageUrl().isEmpty()) {
                combo.setImageUrl(baseUrl + "/uploads/" + combo.getImageUrl());
            }
        }).collect(Collectors.toList());
    }
}