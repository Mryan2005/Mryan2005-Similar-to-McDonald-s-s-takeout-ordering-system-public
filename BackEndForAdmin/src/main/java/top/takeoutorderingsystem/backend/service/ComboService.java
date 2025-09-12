package top.takeoutorderingsystem.backend.service;

import top.takeoutorderingsystem.backend.pojo.dto.ComboDto;
import java.util.List;

public interface ComboService {
    ComboDto createCombo(ComboDto comboDto);
    ComboDto updateCombo(Integer id, ComboDto comboDto);
    void deleteCombo(Integer id);
    ComboDto getComboById(Integer id);
    List<ComboDto> getAllCombos();
    long countCombos();
}
