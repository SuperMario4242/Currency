package com.javamastery.currency.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfiguration {

  @Bean
  public OpenAPI customOpenAPI() {
    return new OpenAPI()
        .info(new Info()
            .title("Currency Exchange API")
            .version("1.0.0")
            .description("API documentation for currency exchange service")
            .contact(new Contact()
                .name("Rafal Paskevic")
                .email("r.paskevic@godeltech.com")));
  }
}
