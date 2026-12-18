package com.unou.presentation.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final String CONTROLLER = "com.unou.presentation.rest.controller";

    /**
     * Server URL tÆ°Æ¡ng Ä‘á»‘i "/": Swagger "Try it out" luÃ´n gá»i Ä‘Ãºng host/cá»•ng/giao thá»©c Ä‘ang má»Ÿ trang
     * (localhost, IP VPS, domain sau proxy HTTPS), trÃ¡nh lá»—i "Failed to fetch / CORS".
     */
    @Bean
    public OpenAPI unouOpenApi() {
        return new OpenAPI()
                .info(new Info().title("Unou API").version("v1"))
                .components(new Components().addSecuritySchemes("bearerAuth", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .servers(List.of(new Server().url("/")));
    }

    @Bean
    public GroupedOpenApi authAdminApi() {
        return GroupedOpenApi.builder().group("auth-admin")
                .displayName("0. Tài khoản quản trị")
                .packagesToScan(CONTROLLER + ".auth.admin")
                .pathsToMatch("/api/v1/auth/admin/**")
                .build();
    }

    @Bean
    public GroupedOpenApi authCustomerApi() {
        return GroupedOpenApi.builder().group("auth-customer")
                .displayName("0. Tài khoản khách hàng")
                .packagesToScan(CONTROLLER + ".auth.customer")
                .pathsToMatch("/api/v1/auth/customer/**")
                .build();
    }


    @Bean
    public GroupedOpenApi systemAdminApi() {
        return GroupedOpenApi.builder().group("system-admin")
                .displayName("4. Hệ thống (quản trị)")
                .packagesToScan(CONTROLLER + ".system.admin")
                .pathsToMatch("/api/v1/system/admin/**")
                .addOpenApiCustomizer(OpenApiConfig::requireBearer)
                .build();
    }

    @Bean
    public GroupedOpenApi systemCustomerApi() {
        return GroupedOpenApi.builder().group("system-customer")
                .displayName("4. Hệ thống (người dùng)")
                .packagesToScan(CONTROLLER + ".system.customer")
                .pathsToMatch("/api/v1/system/notifications/**")
                .addOpenApiCustomizer(OpenApiConfig::requireBearer)
                .build();
    }

    @Bean
    public GroupedOpenApi travelAdminApi() {
        return GroupedOpenApi.builder()
                .group("travel-admin")
                .displayName("1. Du lịch và sự kiện (admin)")
                .packagesToScan(CONTROLLER + ".travel.admin", CONTROLLER + ".travel.customer")
                .addOpenApiCustomizer(OpenApiConfig::requireBearer)
                .addOpenApiCustomizer(openApi -> {
                    removeOperation(openApi, "/api/v1/tours", PathItem.HttpMethod.GET);
                    removeOperation(openApi, "/api/v1/tours/{slug}", PathItem.HttpMethod.GET);
                    removeOperation(openApi, "/api/v1/bookings", PathItem.HttpMethod.POST);
                    removeOperation(openApi, "/api/v1/bookings/lookup", PathItem.HttpMethod.GET);
                    removeOperation(openApi, "/api/v1/bookings/{code}", PathItem.HttpMethod.GET);
                    removeOperation(openApi, "/api/v1/bookings/my-trips", PathItem.HttpMethod.GET);
                    removeOperation(openApi, "/api/v1/destinations", PathItem.HttpMethod.GET);
                    removeOperation(openApi, "/api/v1/destinations/{slug}", PathItem.HttpMethod.GET);
                    removeOperation(openApi, "/api/v1/guides", PathItem.HttpMethod.GET);
                    removeOperation(openApi, "/api/v1/guides/{slug}", PathItem.HttpMethod.GET);
                    removeOperation(openApi, "/api/v1/guides/categories", PathItem.HttpMethod.GET);
                    removeOperation(openApi, "/api/v1/tours/categories", PathItem.HttpMethod.GET);
                    removeOperation(openApi, "/api/v1/travel-companies/{slug}", PathItem.HttpMethod.GET);
                })
                .build();
    }

    @Bean
    public GroupedOpenApi travelCustomerApi() {
        return GroupedOpenApi.builder()
                .group("travel-customer")
                .displayName("1. Du lịch và sự kiện (customer)")
                .packagesToScan(CONTROLLER + ".travel.customer")
                .addOpenApiCustomizer(OpenApiConfig::requireBearer)
                .addOpenApiCustomizer(openApi -> {
                    removeOperation(openApi, "/api/v1/bookings/{code}/status", PathItem.HttpMethod.PATCH);
                    removeOperation(openApi, "/api/v1/guides/admin", PathItem.HttpMethod.POST);
                    removeOperation(openApi, "/api/v1/guides/admin/{id}", PathItem.HttpMethod.PUT);
                })
                .build();
    }

    private static void requireBearer(OpenAPI openApi) {
        if (openApi.getPaths() == null) return;
        var requirement = new SecurityRequirement().addList("bearerAuth");
        openApi.getPaths().values().forEach(path -> path.readOperations()
                .forEach(operation -> operation.addSecurityItem(requirement)));
    }

    private static void removeOperation(OpenAPI openApi, String path, PathItem.HttpMethod method) {
        PathItem pathItem = openApi.getPaths().get(path);
        if (pathItem == null) return;
        switch (method) {
            case GET -> pathItem.setGet(null);
            case POST -> pathItem.setPost(null);
            case PUT -> pathItem.setPut(null);
            case PATCH -> pathItem.setPatch(null);
            case DELETE -> pathItem.setDelete(null);
            default -> { return; }
        }
        if (pathItem.readOperations().isEmpty()) openApi.getPaths().remove(path);
    }

    @Bean
    public GroupedOpenApi organizationAdminApi() {
        return GroupedOpenApi.builder()
                .group("organization-admin")
                .displayName("3. Doanh nghiệp (admin)")
                .packagesToScan(CONTROLLER + ".organization.admin")
                .addOpenApiCustomizer(OpenApiConfig::requireBearer)
                .build();
    }

    @Bean
    public GroupedOpenApi organizationCustomerApi() {
        return GroupedOpenApi.builder()
                .group("organization-customer")
                .displayName("3. Doanh nghiệp (customer)")
                .packagesToScan(CONTROLLER + ".organization.customer")
                .addOpenApiCustomizer(OpenApiConfig::requireBearer)
                .build();
    }

}
