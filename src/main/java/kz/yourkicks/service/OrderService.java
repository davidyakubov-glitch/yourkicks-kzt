package kz.yourkicks.service;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;
import kz.yourkicks.dto.CheckoutRequest;
import kz.yourkicks.dto.OrderStatusUpdateRequest;
import kz.yourkicks.exception.ResourceNotFoundException;
import kz.yourkicks.model.Cart;
import kz.yourkicks.model.CartItem;
import kz.yourkicks.model.CustomerOrder;
import kz.yourkicks.model.OrderItem;
import kz.yourkicks.model.Sneaker;
import kz.yourkicks.repository.CustomerOrderRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final CustomerOrderRepository customerOrderRepository;
    private final CartService cartService;
    private final SneakerService sneakerService;
    private final UserService userService;

    public OrderService(
            CustomerOrderRepository customerOrderRepository,
            CartService cartService,
            SneakerService sneakerService,
            UserService userService
    ) {
        this.customerOrderRepository = customerOrderRepository;
        this.cartService = cartService;
        this.sneakerService = sneakerService;
        this.userService = userService;
    }

    public List<CustomerOrder> findAll() {
        return customerOrderRepository.findAll();
    }

    public List<CustomerOrder> findByUser(Long userId) {
        return customerOrderRepository.findByUserId(userId);
    }

    public CustomerOrder findById(Long id) {
        return customerOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }

    @Transactional
    public CustomerOrder checkout(Long userId, CheckoutRequest request) {
        Cart cart = cartService.getOrCreateCart(userId);
        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }

        CustomerOrder order = new CustomerOrder();
        order.setUser(userService.findById(userId));
        order.setDeliveryAddress(request.getDeliveryAddress());

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            Sneaker sneaker = cartItem.getSneaker();
            if (sneaker.getStockQuantity() < cartItem.getQuantity()) {
                throw new IllegalStateException("Not enough stock for sneaker: " + sneaker.getName());
            }
            sneaker.setStockQuantity(sneaker.getStockQuantity() - cartItem.getQuantity());
            sneakerService.save(sneaker);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setSneaker(sneaker);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(sneaker.getPrice());
            order.getItems().add(orderItem);

            total = total.add(sneaker.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }
        order.setTotalPrice(total);
        CustomerOrder savedOrder = customerOrderRepository.save(order);
        cartService.clear(userId);
        return savedOrder;
    }

    public CustomerOrder updateStatus(Long id, OrderStatusUpdateRequest request) {
        CustomerOrder order = findById(id);
        order.setStatus(request.getStatus());
        return customerOrderRepository.save(order);
    }
}
