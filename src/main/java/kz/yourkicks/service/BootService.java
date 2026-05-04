package kz.yourkicks.service;

import java.math.BigDecimal;
import java.util.List;
import kz.yourkicks.dto.BootRequest;
import kz.yourkicks.exception.ResourceNotFoundException;
import kz.yourkicks.model.Boot;
import kz.yourkicks.repository.BootRepository;
import org.springframework.stereotype.Service;

@Service
public class BootService {
    private final BootRepository bootRepository;
    private final ShopService shopService;

    public BootService(BootRepository bootRepository, ShopService shopService) {
        this.bootRepository = bootRepository;
        this.shopService = shopService;
    }

    public List<Boot> search(Long shopId, String brand, BigDecimal minPrice, BigDecimal maxPrice, String search) {
        return bootRepository.search(shopId, brand, minPrice, maxPrice, search);
    }

    public Boot findById(Long id) {
        return bootRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Boot not found: " + id));
    }

    public Boot create(BootRequest request) {
        Boot boot = new Boot();
        apply(request, boot);
        return bootRepository.save(boot);
    }

    public Boot update(Long id, BootRequest request) {
        Boot boot = findById(id);
        apply(request, boot);
        return bootRepository.save(boot);
    }

    public Boot save(Boot boot) {
        return bootRepository.save(boot);
    }

    public void delete(Long id) {
        bootRepository.delete(findById(id));
    }

    private void apply(BootRequest request, Boot boot) {
        boot.setName(request.getName());
        boot.setBrand(request.getBrand());
        boot.setDescription(request.getDescription());
        boot.setPrice(request.getPrice());
        boot.setSize(request.getSize());
        boot.setStockQuantity(request.getStockQuantity());
        boot.setImageUrl(request.getImageUrl());
        boot.setShop(shopService.findById(request.getShopId()));
    }
}
