package com.unou.presentation.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Chia Swagger UI theo nhóm tính năng (ô "Select a definition").
 * Mỗi nhóm lấy controller trong package riêng: {@code rest.controller.<nhóm>}.
 * Thêm nhóm mới (Khám phá, Doanh nghiệp, Hệ thống) khi có controller trong package tương ứng.
 */
@Configuration
public class OpenApiConfig {

    private static final String CONTROLLER = "com.unou.presentation.rest.controller";

    /**
     * Server URL tương đối "/": Swagger "Try it out" luôn gọi đúng host/cổng/giao thức đang mở trang
     * (localhost, IP VPS, domain sau proxy HTTPS), tránh lỗi "Failed to fetch / CORS".
     */
    @Bean
    public OpenAPI unouOpenApi() {
        return new OpenAPI()
                .info(new Info().title("Unou API").version("v1"))
                .servers(List.of(new Server().url("/")));
    }

    @Bean
    public GroupedOpenApi travelApi() {
        return GroupedOpenApi.builder()
                .group("travel")
                .displayName("1. Du lịch và sự kiện")
                .packagesToScan(CONTROLLER + ".travel")
                .build();
    }

    @Bean
    public GroupedOpenApi sampleApi() {
        return GroupedOpenApi.builder()
                .group("sample")
                .displayName("Mẫu (Sample)")
                .pathsToMatch("/api/v1/samples/**")
                .build();
    }
}
