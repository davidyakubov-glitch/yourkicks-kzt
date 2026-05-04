package kz.yourkicks.service;

import java.util.List;
import kz.yourkicks.exception.ResourceNotFoundException;
import kz.yourkicks.model.SizeOption;
import kz.yourkicks.repository.SizeOptionRepository;
import org.springframework.stereotype.Service;

@Service
public class SizeOptionService {
    private final SizeOptionRepository sizeOptionRepository;

    public SizeOptionService(SizeOptionRepository sizeOptionRepository) {
        this.sizeOptionRepository = sizeOptionRepository;
    }

    public List<SizeOption> findAll() {
        return sizeOptionRepository.findAll();
    }

    public SizeOption findById(Long id) {
        return sizeOptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Size not found: " + id));
    }

    public SizeOption create(SizeOption sizeOption) {
        sizeOption.setId(null);
        return sizeOptionRepository.save(sizeOption);
    }

    public SizeOption update(Long id, SizeOption request) {
        SizeOption sizeOption = findById(id);
        sizeOption.setValue(request.getValue());
        return sizeOptionRepository.save(sizeOption);
    }

    public void delete(Long id) {
        sizeOptionRepository.delete(findById(id));
    }
}
