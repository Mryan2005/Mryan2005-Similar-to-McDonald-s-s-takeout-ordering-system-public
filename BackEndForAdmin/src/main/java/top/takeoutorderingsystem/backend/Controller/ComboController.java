package top.takeoutorderingsystem.backend.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import top.takeoutorderingsystem.backend.pojo.dto.ComboDto;
import top.takeoutorderingsystem.backend.service.ComboService;

import java.util.List;

@RestController
@RequestMapping("/api/combos")
public class ComboController {

    @Autowired
    private ComboService comboService;

    @PostMapping("/add")
    public ComboDto createCombo(@RequestBody ComboDto comboDto) {
        return comboService.createCombo(comboDto);
    }

    @PutMapping("/{id}")
    public ComboDto updateCombo(@PathVariable Integer id, @RequestBody ComboDto comboDto) {
        return comboService.updateCombo(id, comboDto);
    }

    @DeleteMapping("/{id}")
    public void deleteCombo(@PathVariable Integer id) {
        comboService.deleteCombo(id);
    }

    @GetMapping("/{id}")
    public ComboDto getComboById(@PathVariable Integer id) {
        return comboService.getComboById(id);
    }

    @GetMapping
    public List<ComboDto> getAllCombos() {
        return comboService.getAllCombos();
    }

    @GetMapping("/count")
    public long countCombos() {
        return comboService.countCombos();
    }
}
