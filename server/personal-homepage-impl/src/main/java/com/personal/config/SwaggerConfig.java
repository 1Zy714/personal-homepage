package com.personal.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("个人主页 API")
                        .version("1.0.0")
                        .description("个人主页前后端分离项目接口文档")
                        .contact(new Contact().name("developer").email("admin@example.com"))
                        .license(new License().name("Apache 2.0")));
    }
}