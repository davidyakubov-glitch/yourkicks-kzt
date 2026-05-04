package kz.yourkicks.service;

import jakarta.transaction.Transactional;
import kz.yourkicks.dto.AddToCartRequest;
import kz.yourkicks.exception.ResourceNotFoundException;
import kz.yourkicks.model.Cart;
import kz.yourkicks.model.CartItem;
import kz.yourkicks.model.Sneaker;
import kz.yourkicks.repository.CartRepository;
import org.springframework.stereotype.Service;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final UserService userService;
    private final SneakerService sneakerService;

    public CartService(CartRepository cartRepository, UserService userService, SneakerService sneakerService) {
        this.cartRepository = cartRepository;
        this.userService = userService;
        this.sneakerService = sneakerService;
    }

    public Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(userService.findById(userId));
            return cartRepository.save(cart);
        });
    }

    @Transactional
    public Cart addItem(Long userId, AddToCartRequest request) {
        Cart cart = getOrCreateCart(userId);
        Sneaker sneaker = sneakerService.findById(request.getSneakerId());
        if (sneaker.getStockQuantity() < request.getQuantity()) {
            throw new IllegalStateException("Not enough stock for sneaker: " + sneaker.getName());
        }

        CartItem item = cart.getItems().stream()
                .filter(existing -> existing.getSneaker().getId().equals(sneaker.getId()))
                .findFirst()
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setCart(cart);
                    newItem.setSneaker(sneaker);
                    newItem.setQuantity(0);
                    cart.getItems().add(newItem);
                    return newItem;
                });
        int newQuantity = item.getQuantity() + request.getQuantity();
        if (sneaker.getStockQuantity() < newQuantity) {
            throw new IllegalStateException("Not enough stock for sneaker: " + sneaker.getName());
        }
        item.setQuantity(newQuantity);
        return cartRepository.save(cart);
    }

    @Transactional
    public Cart removeItem(Long userId, Long itemId) {
        Cart cart = getOrCreateCart(userId);
        boolean removed = cart.getItems().removeIf(item -> item.getId().equals(itemId));
        if (!removed) {
            throw new ResourceNotFoundException("Cart item not found: " + itemId);
        }
        return cartRepository.save(cart);
    }

    @Transactional
    public Cart clear(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
        return cartRepository.save(cart);
    }
}
