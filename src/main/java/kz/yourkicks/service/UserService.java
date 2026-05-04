package kz.yourkicks.service;

import java.util.List;
import kz.yourkicks.dto.UserRequest;
import kz.yourkicks.exception.ResourceNotFoundException;
import kz.yourkicks.model.User;
import kz.yourkicks.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    public User create(UserRequest request) {
        User user = new User();
        apply(request, user);
        return userRepository.save(user);
    }

    public User update(Long id, UserRequest request) {
        User user = findById(id);
        apply(request, user);
        return userRepository.save(user);
    }

    public void delete(Long id) {
        userRepository.delete(findById(id));
    }

    private void apply(UserRequest request, User user) {
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole(request.getRole());
    }
}
