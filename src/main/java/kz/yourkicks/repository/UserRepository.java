package kz.yourkicks.repository;

import java.util.Optional;
import kz.yourkicks.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
