package com.misterbugs.engineer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Lottery System Backend API")
                        .version("v1")
                        .description("Backend API documentation for Lottery System project")
                        .contact(new Contact().name("Haiyang").url("https://github.com/Mister-Bugs"))
                        .license(new License().name("Private Repository")));
    }
}
