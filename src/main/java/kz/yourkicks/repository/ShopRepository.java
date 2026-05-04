package kz.yourkicks.repository;

import java.util.List;
import kz.yourkicks.model.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopRepository extends JpaRepository<Shop, Long> {
    List<Shop> findByCountryId(Long countryId);
}
