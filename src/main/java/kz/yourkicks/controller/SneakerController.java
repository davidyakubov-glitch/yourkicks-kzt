package kz.yourkicks.controller;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import kz.yourkicks.dto.SneakerRequest;
import kz.yourkicks.model.Sneaker;
import kz.yourkicks.service.SneakerService;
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
@RequestMapping("/api/sneakers")
public class SneakerController {
    private final SneakerService sneakerService;

    public SneakerController(SneakerService sneakerService) {
        this.sneakerService = sneakerService;
    }

    @GetMapping
    public List<Sneaker> search(
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String search
    ) {
        return sneakerService.search(brandId, categoryId, minPrice, maxPrice, search);
    }

    @GetMapping("/{id}")
    public Sneaker findById(@PathVariable Long id) {
        return sneakerService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sneaker create(@Valid @RequestBody SneakerRequest request) {
        return sneakerService.create(request);
    }

    @PutMapping("/{id}")
    public Sneaker update(@PathVariable Long id, @Valid @RequestBody SneakerRequest request) {
        return sneakerService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        sneakerService.delete(id);
    }
}
