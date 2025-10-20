package com.onlinechat.config.swagger;


import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

/**
 * 📘 Swagger / OpenAPI Configuration for OnlineChat Application.
 *
 * 🇬🇧 ENGLISH:
 * Defines metadata and documentation settings for REST API endpoints.
 *
 * 🇮🇷 فارسی:
 * پیکربندی Swagger برای مستندسازی تمام APIهای پروژه چت.
 * این تنظیمات شامل عنوان، توضیحات، ورژن، و سرورهای پیش‌فرض است.
 */
@Configuration
public class SwaggerConfig {

/*    @Bean
    public OpenAPI chatAppOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("💬 Online Chat REST API")
                        .description("This is the backend API documentation for OnlineChat project. " +
                                "You can use this interface to test and explore the endpoints easily.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Milad Rostami")
                                .email("miladrostami24@gamil.com")
                                .url("https://github.com/miladrostami-devjava")))
                .servers(List.of(
                        new Server().url("http://localhost:1376").description("Local Server")
                ));
    }*/


    @Bean
    public OpenAPI customOpenAPI(@Value("${springdoc.version}") String appVersion) {
        return new OpenAPI()
                .components(new Components().addSecuritySchemes("basicScheme",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                .info(new Info().title("Chat Application REST API").version(appVersion)
                        .license(new License().name("Apache 2.0").url("http://springdoc.org")));
    }



}
