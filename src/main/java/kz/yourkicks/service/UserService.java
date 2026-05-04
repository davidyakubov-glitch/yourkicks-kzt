package kz.yourkicks.service;

import java.util.List;
import kz.yourkicks.dto.UserRequest;
import kz.yourkicks.exception.ResourceNotFoundException;
import kz.yourkicks.model.AppUser;
import kz.yourkicks.repository.AppUserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final AppUserRepository appUserRepository;

    public UserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public List<AppUser> findAll() {
        return appUserRepository.findAll();
    }

    public AppUser findById(Long id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    public AppUser create(UserRequest request) {
        AppUser user = new AppUser();
        apply(request, user);
        return appUserRepository.save(user);
    }

    public AppUser update(Long id, UserRequest request) {
        AppUser user = findById(id);
        apply(request, user);
        return appUserRepository.save(user);
    }

    public void delete(Long id) {
        appUserRepository.delete(findById(id));
    }

    private void apply(UserRequest request, AppUser user) {
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole(request.getRole());
    }
}
