package kz.yourkicks.config;

import java.math.BigDecimal;
import java.util.List;
import kz.yourkicks.dto.BootRequest;
import kz.yourkicks.dto.OrderItemRequest;
import kz.yourkicks.dto.OrderRequest;
import kz.yourkicks.dto.ShopRequest;
import kz.yourkicks.dto.UserRequest;
import kz.yourkicks.model.Country;
import kz.yourkicks.model.Shop;
import kz.yourkicks.model.User;
import kz.yourkicks.model.UserRole;
import kz.yourkicks.service.BootService;
import kz.yourkicks.service.CountryService;
import kz.yourkicks.service.OrderService;
import kz.yourkicks.service.ShopService;
import kz.yourkicks.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seedData(
            CountryService countryService,
            ShopService shopService,
            BootService bootService,
            UserService userService,
            OrderService orderService
    ) {
        return args -> {
            Country kazakhstan = countryService.create(new Country("Kazakhstan", "KZ"));
            Country unitedStates = countryService.create(new Country("United States", "US"));

            Shop astanaShop = createShop(shopService, "YOURKICKS Astana", "Astana", "Mangilik El 55", "+77000000010", kazakhstan.getId());
            Shop almatyShop = createShop(shopService, "YOURKICKS Almaty", "Almaty", "Abay Avenue 101", "+77000000011", kazakhstan.getId());
            createShop(shopService, "YOURKICKS Online US", "New York", "5th Avenue 1", "+12020000000", unitedStates.getId());

            createBoot(bootService, "Air Max Pulse", "Nike", "City sneaker with soft cushioning", new BigDecimal("64990"), 42.0, 18, astanaShop.getId());
            createBoot(bootService, "Ultraboost Light", "Adidas", "Responsive running boot for daily training", new BigDecimal("79990"), 41.0, 12, astanaShop.getId());
            createBoot(bootService, "550 White Green", "New Balance", "Retro basketball boot for streetwear", new BigDecimal("58990"), 43.0, 9, almatyShop.getId());

            User admin = createUser(userService, "YOURKICKS Admin", "admin@yourkicks.kz", "+77000000001", UserRole.ADMIN);
            User customer = createUser(userService, "Demo Customer", "customer@yourkicks.kz", "+77000000002", UserRole.CUSTOMER);

            OrderItemRequest item = new OrderItemRequest();
            item.setBootId(1L);
            item.setQuantity(1);

            OrderRequest order = new OrderRequest();
            order.setUserId(customer.getId());
            order.setDeliveryAddress("Astana, Mangilik El 55");
            order.setItems(List.of(item));
            orderService.create(order);
        };
    }

    private Shop createShop(ShopService shopService, String name, String city, String address, String phone, Long countryId) {
        ShopRequest request = new ShopRequest();
        request.setName(name);
        request.setCity(city);
        request.setAddress(address);
        request.setPhone(phone);
        request.setCountryId(countryId);
        return shopService.create(request);
    }

    private void createBoot(
            BootService bootService,
            String name,
            String brand,
            String description,
            BigDecimal price,
            Double size,
            Integer stockQuantity,
            Long shopId
    ) {
        BootRequest request = new BootRequest();
        request.setName(name);
        request.setBrand(brand);
        request.setDescription(description);
        request.setPrice(price);
        request.setSize(size);
        request.setStockQuantity(stockQuantity);
        request.setImageUrl("https://images.unsplash.com/photo-1542291026-7eec264c27ff");
        request.setShopId(shopId);
        bootService.create(request);
    }

    private User createUser(UserService userService, String fullName, String email, String phone, UserRole role) {
        UserRequest request = new UserRequest();
        request.setFullName(fullName);
        request.setEmail(email);
        request.setPhone(phone);
        request.setRole(role);
        return userService.create(request);
    }
}
