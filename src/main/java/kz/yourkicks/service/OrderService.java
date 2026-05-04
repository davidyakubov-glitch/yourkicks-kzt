package kz.yourkicks.service;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;
import kz.yourkicks.dto.OrderItemRequest;
import kz.yourkicks.dto.OrderRequest;
import kz.yourkicks.dto.OrderStatusUpdateRequest;
import kz.yourkicks.exception.ResourceNotFoundException;
import kz.yourkicks.model.Boot;
import kz.yourkicks.model.Order;
import kz.yourkicks.model.OrderItem;
import kz.yourkicks.repository.OrderRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserService userService;
    private final BootService bootService;

    public OrderService(OrderRepository orderRepository, UserService userService, BootService bootService) {
        this.orderRepository = orderRepository;
        this.userService = userService;
        this.bootService = bootService;
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public List<Order> findByUser(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }

    @Transactional
    public Order create(OrderRequest request) {
        Order order = new Order();
        order.setUser(userService.findById(request.getUserId()));
        order.setDeliveryAddress(request.getDeliveryAddress());

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.getItems()) {
            Boot boot = bootService.findById(itemRequest.getBootId());
            if (orderRepository.existsActiveOrderForBootByAnotherUser(boot.getId(), request.getUserId())) {
                throw new IllegalStateException("Boot already ordered by another user: " + boot.getId());
            }
            if (boot.getStockQuantity() < itemRequest.getQuantity()) {
                throw new IllegalStateException("Not enough stock for boot: " + boot.getName());
            }

            boot.setStockQuantity(boot.getStockQuantity() - itemRequest.getQuantity());
            bootService.save(boot);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setBoot(boot);
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(boot.getPrice());
            order.getItems().add(item);
            total = total.add(boot.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())));
        }

        order.setTotalPrice(total);
        return orderRepository.save(order);
    }

    public Order updateStatus(Long id, OrderStatusUpdateRequest request) {
        Order order = findById(id);
        order.setStatus(request.getStatus());
        return orderRepository.save(order);
    }

    public void delete(Long id) {
        orderRepository.delete(findById(id));
    }
}
