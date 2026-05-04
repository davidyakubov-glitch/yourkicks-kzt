package kz.yourkicks.config;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import kz.yourkicks.dto.SneakerRequest;
import kz.yourkicks.dto.UserRequest;
import kz.yourkicks.model.Brand;
import kz.yourkicks.model.Category;
import kz.yourkicks.model.SizeOption;
import kz.yourkicks.model.UserRole;
import kz.yourkicks.service.BrandService;
import kz.yourkicks.service.CategoryService;
import kz.yourkicks.service.SizeOptionService;
import kz.yourkicks.service.SneakerService;
import kz.yourkicks.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seedData(
            BrandService brandService,
            CategoryService categoryService,
            SizeOptionService sizeOptionService,
            SneakerService sneakerService,
            UserService userService
    ) {
        return args -> {
            Brand nike = brandService.create(new Brand("Nike", "USA"));
            Brand adidas = brandService.create(new Brand("Adidas", "Germany"));
            Brand newBalance = brandService.create(new Brand("New Balance", "USA"));

            Category lifestyle = categoryService.create(new Category("Lifestyle", "Everyday streetwear sneakers"));
            Category running = categoryService.create(new Category("Running", "Lightweight sneakers for running"));
            Category basketball = categoryService.create(new Category("Basketball", "High support court sneakers"));

            List<SizeOption> sizes = List.of(
                    sizeOptionService.create(new SizeOption(39.0)),
                    sizeOptionService.create(new SizeOption(40.0)),
                    sizeOptionService.create(new SizeOption(41.0)),
                    sizeOptionService.create(new SizeOption(42.0)),
                    sizeOptionService.create(new SizeOption(43.0)),
                    sizeOptionService.create(new SizeOption(44.0))
            );

            UserRequest admin = new UserRequest();
            admin.setFullName("YOURKICKS Admin");
            admin.setEmail("admin@yourkicks.kz");
            admin.setPhone("+77000000001");
            admin.setRole(UserRole.ADMIN);
            userService.create(admin);

            UserRequest customer = new UserRequest();
            customer.setFullName("Demo Customer");
            customer.setEmail("customer@yourkicks.kz");
            customer.setPhone("+77000000002");
            customer.setRole(UserRole.CUSTOMER);
            userService.create(customer);

            createSneaker(sneakerService, "Air Max Pulse", nike.getId(), lifestyle.getId(), "Balanced comfort for daily city wear", "https://images.unsplash.com/photo-1542291026-7eec264c27ff", new BigDecimal("64990"), 18, Set.of(sizes.get(1).getId(), sizes.get(2).getId(), sizes.get(3).getId()));
            createSneaker(sneakerService, "Ultraboost Light", adidas.getId(), running.getId(), "Responsive running model with soft cushioning", "https://images.unsplash.com/photo-1608231387042-66d1773070a5", new BigDecimal("79990"), 12, Set.of(sizes.get(2).getId(), sizes.get(3).getId(), sizes.get(4).getId()));
            createSneaker(sneakerService, "550 White Green", newBalance.getId(), basketball.getId(), "Retro basketball silhouette for everyday outfits", "https://images.unsplash.com/photo-1600185365483-26d7a4cc7519", new BigDecimal("58990"), 9, Set.of(sizes.get(0).getId(), sizes.get(1).getId(), sizes.get(2).getId(), sizes.get(5).getId()));
        };
    }

    private void createSneaker(
            SneakerService sneakerService,
            String name,
            Long brandId,
            Long categoryId,
            String description,
            String imageUrl,
            BigDecimal price,
            Integer stockQuantity,
            Set<Long> sizeIds
    ) {
        SneakerRequest request = new SneakerRequest();
        request.setName(name);
        request.setBrandId(brandId);
        request.setCategoryId(categoryId);
        request.setDescription(description);
        request.setImageUrl(imageUrl);
        request.setPrice(price);
        request.setStockQuantity(stockQuantity);
        request.setSizeIds(sizeIds);
        sneakerService.create(request);
    }
}
