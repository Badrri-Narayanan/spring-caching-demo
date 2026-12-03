package com.location.map.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI myOpenAPI() {
        Contact contact = new Contact()
                .email("badrri1995@gmail.com")
                .name("Badrri Narayanan")
                .url("https://badrri-narayanan.github.io");

        License mitLicense = new License().name("MIT License").url("https://choosealicense.com/licenses/mit/");

        Info info = new Info()
                .title("Spring Caching Demo API")
                .version("1.0")
                .contact(contact)
                .description("Countries and cities served through Spring's cache abstraction, backed by Caffeine.")
                .license(mitLicense);

        return new OpenAPI().info(info);
    }
}
