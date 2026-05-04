package kz.yourkicks.repository;

import java.math.BigDecimal;
import java.util.List;
import kz.yourkicks.model.Boot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BootRepository extends JpaRepository<Boot, Long> {
    @Query("""
            select b from Boot b
            where (:shopId is null or b.shop.id = :shopId)
              and (:brand is null or lower(b.brand) = lower(:brand))
              and (:minPrice is null or b.price >= :minPrice)
              and (:maxPrice is null or b.price <= :maxPrice)
              and (:search is null or lower(b.name) like lower(concat('%', :search, '%')))
            """)
    List<Boot> search(
            @Param("shopId") Long shopId,
            @Param("brand") String brand,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("search") String search
    );
}
