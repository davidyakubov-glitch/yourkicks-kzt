package kz.yourkicks.repository;

import java.math.BigDecimal;
import java.util.List;
import kz.yourkicks.model.Sneaker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SneakerRepository extends JpaRepository<Sneaker, Long> {
    @Query("""
            select distinct s from Sneaker s
            where (:brandId is null or s.brand.id = :brandId)
              and (:categoryId is null or s.category.id = :categoryId)
              and (:minPrice is null or s.price >= :minPrice)
              and (:maxPrice is null or s.price <= :maxPrice)
              and (:search is null or lower(s.name) like lower(concat('%', :search, '%')))
            """)
    List<Sneaker> search(
            @Param("brandId") Long brandId,
            @Param("categoryId") Long categoryId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("search") String search
    );
}
