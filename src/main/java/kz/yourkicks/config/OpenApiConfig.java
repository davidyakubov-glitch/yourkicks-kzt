package kz.yourkicks.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI yourkicksOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("YOURKICKS.KZT API")
                        .version("1.0.0")
                        .description("REST API for a Java Spring sneaker store final project."));
    }
}
