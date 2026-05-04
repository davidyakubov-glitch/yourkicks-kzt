package kz.yourkicks.controller;

import jakarta.validation.Valid;
import java.util.List;
import kz.yourkicks.model.SizeOption;
import kz.yourkicks.service.SizeOptionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sizes")
public class SizeOptionController {
    private final SizeOptionService sizeOptionService;

    public SizeOptionController(SizeOptionService sizeOptionService) {
        this.sizeOptionService = sizeOptionService;
    }

    @GetMapping
    public List<SizeOption> findAll() {
        return sizeOptionService.findAll();
    }

    @GetMapping("/{id}")
    public SizeOption findById(@PathVariable Long id) {
        return sizeOptionService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SizeOption create(@Valid @RequestBody SizeOption sizeOption) {
        return sizeOptionService.create(sizeOption);
    }

    @PutMapping("/{id}")
    public SizeOption update(@PathVariable Long id, @Valid @RequestBody SizeOption sizeOption) {
        return sizeOptionService.update(id, sizeOption);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        sizeOptionService.delete(id);
    }
}
