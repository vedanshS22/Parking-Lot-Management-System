package com.smartparking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI parkingOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Smart Parking Lot API")
                        .description("Vehicle entry/exit, spot allocation, and fee calculation")
                        .version("1.0"));
    }
}
