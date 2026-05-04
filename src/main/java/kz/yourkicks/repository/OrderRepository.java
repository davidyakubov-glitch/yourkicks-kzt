package kz.yourkicks.repository;

import java.util.List;
import kz.yourkicks.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);

    @Query("""
            select count(o) > 0 from CustomerOrder o
            join o.items item
            where item.boot.id = :bootId
              and o.user.id <> :userId
              and o.status <> kz.yourkicks.model.OrderStatus.CANCELLED
            """)
    boolean existsActiveOrderForBootByAnotherUser(@Param("bootId") Long bootId, @Param("userId") Long userId);
}
