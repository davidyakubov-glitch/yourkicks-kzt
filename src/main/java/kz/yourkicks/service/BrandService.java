package kz.yourkicks.service;

import java.util.List;
import kz.yourkicks.exception.ResourceNotFoundException;
import kz.yourkicks.model.Brand;
import kz.yourkicks.repository.BrandRepository;
import org.springframework.stereotype.Service;

@Service
public class BrandService {
    private final BrandRepository brandRepository;

    public BrandService(BrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    public List<Brand> findAll() {
        return brandRepository.findAll();
    }

    public Brand findById(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found: " + id));
    }

    public Brand create(Brand brand) {
        brand.setId(null);
        return brandRepository.save(brand);
    }

    public Brand update(Long id, Brand request) {
        Brand brand = findById(id);
        brand.setName(request.getName());
        brand.setCountry(request.getCountry());
        return brandRepository.save(brand);
    }

    public void delete(Long id) {
        brandRepository.delete(findById(id));
    }
}
