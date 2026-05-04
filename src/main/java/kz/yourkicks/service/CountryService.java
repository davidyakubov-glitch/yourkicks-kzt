package kz.yourkicks.service;

import java.util.List;
import kz.yourkicks.exception.ResourceNotFoundException;
import kz.yourkicks.model.Country;
import kz.yourkicks.repository.CountryRepository;
import org.springframework.stereotype.Service;

@Service
public class CountryService {
    private final CountryRepository countryRepository;

    public CountryService(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    public List<Country> findAll() {
        return countryRepository.findAll();
    }

    public Country findById(Long id) {
        return countryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Country not found: " + id));
    }

    public Country create(Country country) {
        country.setId(null);
        return countryRepository.save(country);
    }

    public Country update(Long id, Country request) {
        Country country = findById(id);
        country.setName(request.getName());
        country.setCode(request.getCode());
        return countryRepository.save(country);
    }

    public void delete(Long id) {
        countryRepository.delete(findById(id));
    }
}
