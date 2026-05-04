package kz.yourkicks.controller;

import jakarta.validation.Valid;
import java.util.List;
import kz.yourkicks.dto.CheckoutRequest;
import kz.yourkicks.dto.OrderStatusUpdateRequest;
import kz.yourkicks.model.CustomerOrder;
import kz.yourkicks.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    public List<CustomerOrder> findAll() {
        return orderService.findAll();
    }

    @GetMapping("/orders/{id}")
    public CustomerOrder findById(@PathVariable Long id) {
        return orderService.findById(id);
    }

    @GetMapping("/users/{userId}/orders")
    public List<CustomerOrder> findByUser(@PathVariable Long userId) {
        return orderService.findByUser(userId);
    }

    @PostMapping("/users/{userId}/orders/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerOrder checkout(@PathVariable Long userId, @Valid @RequestBody CheckoutRequest request) {
        return orderService.checkout(userId, request);
    }

    @PatchMapping("/orders/{id}/status")
    public CustomerOrder updateStatus(@PathVariable Long id, @Valid @RequestBody OrderStatusUpdateRequest request) {
        return orderService.updateStatus(id, request);
    }
}
