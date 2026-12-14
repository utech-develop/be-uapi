package com.unou.presentation.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS mở cho mọi origin (FE local, FE deploy, Swagger), mọi method và header.
 * Dùng allowedOriginPatterns("*") thay vì allowedOrigins("*") để được bật allowCredentials
 * (cookie, fetch với credentials: 'include'). Thu hẹp danh sách origin trước khi lên production.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("*")
                .allowedHeaders("*")
                .exposedHeaders("Location", "Content-Disposition", "X-Request-Id")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
