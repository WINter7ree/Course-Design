package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins("http://localhost", "http://127.0.0.1",
                                "http://localhost:8080", "http://127.0.0.1:8080",
                                "http://localhost:3000", "http://127.0.0.1:3000",
                                "null") // 允许文件协议访问
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true)
                        .maxAge(3600);

                // 允许根路径访问
                registry.addMapping("/")
                        .allowedOrigins("*")
                        .allowedMethods("GET");
            }
        };
    }
}