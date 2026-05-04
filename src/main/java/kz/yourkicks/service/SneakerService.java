package kz.yourkicks.service;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import kz.yourkicks.dto.SneakerRequest;
import kz.yourkicks.exception.ResourceNotFoundException;
import kz.yourkicks.model.SizeOption;
import kz.yourkicks.model.Sneaker;
import kz.yourkicks.repository.SneakerRepository;
import org.springframework.stereotype.Service;

@Service
public class SneakerService {
    private final SneakerRepository sneakerRepository;
    private final BrandService brandService;
    private final CategoryService categoryService;
    private final SizeOptionService sizeOptionService;

    public SneakerService(
            SneakerRepository sneakerRepository,
            BrandService brandService,
            CategoryService categoryService,
            SizeOptionService sizeOptionService
    ) {
        this.sneakerRepository = sneakerRepository;
        this.brandService = brandService;
        this.categoryService = categoryService;
        this.sizeOptionService = sizeOptionService;
    }

    public List<Sneaker> search(Long brandId, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, String search) {
        return sneakerRepository.search(brandId, categoryId, minPrice, maxPrice, search);
    }

    public Sneaker findById(Long id) {
        return sneakerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sneaker not found: " + id));
    }

    public Sneaker create(SneakerRequest request) {
        Sneaker sneaker = new Sneaker();
        apply(request, sneaker);
        return sneakerRepository.save(sneaker);
    }

    public Sneaker update(Long id, SneakerRequest request) {
        Sneaker sneaker = findById(id);
        apply(request, sneaker);
        return sneakerRepository.save(sneaker);
    }

    public Sneaker save(Sneaker sneaker) {
        return sneakerRepository.save(sneaker);
    }

    public void delete(Long id) {
        sneakerRepository.delete(findById(id));
    }

    private void apply(SneakerRequest request, Sneaker sneaker) {
        Set<SizeOption> sizes = new LinkedHashSet<>();
        request.getSizeIds().forEach(sizeId -> sizes.add(sizeOptionService.findById(sizeId)));

        sneaker.setName(request.getName());
        sneaker.setDescription(request.getDescription());
        sneaker.setPrice(request.getPrice());
        sneaker.setStockQuantity(request.getStockQuantity());
        sneaker.setImageUrl(request.getImageUrl());
        sneaker.setBrand(brandService.findById(request.getBrandId()));
        sneaker.setCategory(categoryService.findById(request.getCategoryId()));
        sneaker.setSizes(sizes);
    }
}
