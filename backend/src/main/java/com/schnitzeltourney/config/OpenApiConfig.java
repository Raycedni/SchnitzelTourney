package com.schnitzeltourney.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI schnitzeltourneyOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("SchnitzelTourney API")
                .version("1.0")
                .description("Tournament bracket management API"));
    }
}
