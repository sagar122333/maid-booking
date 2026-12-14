package com.example.maidbooking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI maidBookingOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Maid Booking API")
                .version("v1")
                .description("Maid discovery, onboarding, booking, payment and cancellation"));
    }
}
