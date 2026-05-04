package kz.yourkicks.service;

import java.util.List;
import kz.yourkicks.dto.ShopRequest;
import kz.yourkicks.exception.ResourceNotFoundException;
import kz.yourkicks.model.Shop;
import kz.yourkicks.repository.ShopRepository;
import org.springframework.stereotype.Service;

@Service
public class ShopService {
    private final ShopRepository shopRepository;
    private final CountryService countryService;

    public ShopService(ShopRepository shopRepository, CountryService countryService) {
        this.shopRepository = shopRepository;
        this.countryService = countryService;
    }

    public List<Shop> findAll(Long countryId) {
        if (countryId != null) {
            return shopRepository.findByCountryId(countryId);
        }
        return shopRepository.findAll();
    }

    public Shop findById(Long id) {
        return shopRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found: " + id));
    }

    public Shop create(ShopRequest request) {
        Shop shop = new Shop();
        apply(request, shop);
        return shopRepository.save(shop);
    }

    public Shop update(Long id, ShopRequest request) {
        Shop shop = findById(id);
        apply(request, shop);
        return shopRepository.save(shop);
    }

    public void delete(Long id) {
        shopRepository.delete(findById(id));
    }

    private void apply(ShopRequest request, Shop shop) {
        shop.setName(request.getName());
        shop.setCity(request.getCity());
        shop.setAddress(request.getAddress());
        shop.setPhone(request.getPhone());
        shop.setCountry(countryService.findById(request.getCountryId()));
    }
}
