package kz.yourkicks.controller;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import kz.yourkicks.dto.BootRequest;
import kz.yourkicks.model.Boot;
import kz.yourkicks.service.BootService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/boots")
public class BootController {
    private final BootService bootService;

    public BootController(BootService bootService) {
        this.bootService = bootService;
    }

    @GetMapping
    public List<Boot> search(
            @RequestParam(required = false) Long shopId,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String search
    ) {
        return bootService.search(shopId, brand, minPrice, maxPrice, search);
    }

    @GetMapping("/{id}")
    public Boot findById(@PathVariable Long id) {
        return bootService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Boot create(@Valid @RequestBody BootRequest request) {
        return bootService.create(request);
    }

    @PutMapping("/{id}")
    public Boot update(@PathVariable Long id, @Valid @RequestBody BootRequest request) {
        return bootService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        bootService.delete(id);
    }
}
