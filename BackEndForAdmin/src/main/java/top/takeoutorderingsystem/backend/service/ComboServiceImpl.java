package top.takeoutorderingsystem.backend.service;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.takeoutorderingsystem.backend.pojo.dto.ComboDto;
import top.takeoutorderingsystem.backend.pojo.Combo;
import top.takeoutorderingsystem.backend.repository.ComboRepository;
import top.takeoutorderingsystem.backend.service.ComboService;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ComboServiceImpl implements ComboService {

    @Autowired
    private ComboRepository comboRepository;

    @Override
    public ComboDto createCombo(ComboDto comboDto) {
        Combo combo = new Combo();
        BeanUtils.copyProperties(comboDto, combo);
        Combo saved = comboRepository.save(combo);
        ComboDto result = new ComboDto();
        BeanUtils.copyProperties(saved, result);
        return result;
    }

    @Override
    public ComboDto updateCombo(Integer id, ComboDto comboDto) {
        Combo combo = comboRepository.findById(id).orElseThrow();
        BeanUtils.copyProperties(comboDto, combo, "id", "createdAt");
        Combo updated = comboRepository.save(combo);
        ComboDto result = new ComboDto();
        BeanUtils.copyProperties(updated, result);
        return result;
    }

    @Override
    public void deleteCombo(Integer id) {
        comboRepository.deleteById(id);
    }

    @Override
    public ComboDto getComboById(Integer id) {
        Combo combo = comboRepository.findById(id).orElseThrow();
        ComboDto result = new ComboDto();
        BeanUtils.copyProperties(combo, result);
        return result;
    }

    @Override
    public List<ComboDto> getAllCombos() {
        return comboRepository.findAll().stream().map(combo -> {
            ComboDto dto = new ComboDto();
            BeanUtils.copyProperties(combo, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public long countCombos() {
        return comboRepository.count();
    }
}
