package top.takeoutorderingsystem.backend.service;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.pojo.dto.ComboDto;
import top.takeoutorderingsystem.backend.pojo.Combo;
import top.takeoutorderingsystem.backend.repository.ComboRepository;
import java.time.LocalDateTime;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ComboServiceImpl implements ComboService {

    @Autowired
    private ComboRepository comboRepository;

    private Combo find(Integer id) {
        return comboRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "套餐不存在"));
    }

    private ComboDto toDto(Combo combo) {
        ComboDto dto = new ComboDto();
        BeanUtils.copyProperties(combo, dto);
        return dto;
    }

    private ComboDto save(Combo combo, ComboDto input) {
        if (input.getName() == null || input.getName().isBlank()
                || input.getPrice() == null || input.getPrice().signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请检查套餐名称和价格");
        }
        BeanUtils.copyProperties(input, combo, "id", "createdAt", "updatedAt", "isAvailable", "isFeatured", "items");
        if (input.getIsAvailable() != null) combo.setIsAvailable(input.getIsAvailable());
        if (input.getIsFeatured() != null) combo.setIsFeatured(input.getIsFeatured());
        if (input.getItems() != null) {
            combo.setItems(new java.util.ArrayList<>(input.getItems()));
            combo.setLegacyItems(null);
        }
        combo.setUpdatedAt(LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS));
        return toDto(comboRepository.save(combo));
    }

    @Override
    public ComboDto createCombo(ComboDto input) {
        Combo combo = new Combo();
        combo.setCreatedAt(LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS));
        combo.setIsAvailable(true);
        combo.setIsFeatured(false);
        return save(combo, input);
    }

    @Override
    @Transactional
    public ComboDto updateCombo(Integer id, ComboDto input) {
        return save(find(id), input);
    }

    @Override
    public void deleteCombo(Integer id) {
        comboRepository.delete(find(id));
    }

    @Override
    public ComboDto getComboById(Integer id) {
        return toDto(find(id));
    }

    @Override
    public List<ComboDto> getAllCombos() {
        return comboRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public long countCombos() {
        return comboRepository.count();
    }
}
