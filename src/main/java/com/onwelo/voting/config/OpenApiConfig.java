package com.onwelo.voting.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI votingSystemOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Voting System API")
                        .description("System zarządzania głosowaniem w wyborach")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Voting System")
                                .email("contact@example.com")));
    }
}
