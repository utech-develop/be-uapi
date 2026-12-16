package com.unou.presentation.rest.controller.travel.customer;

import com.unou.application.port.in.ListTravelCategoriesUseCase;
import com.unou.application.dto.result.TravelResults.CategoryResult;
import com.unou.presentation.rest.response.travel.TravelCategoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TravelCategoryController {
    private final ListTravelCategoriesUseCase categories;
    @Operation(summary = "Xem chủ đề cẩm nang")
    @GetMapping("/guides/categories") public List<TravelCategoryResponse> guides() { return categories.guides().stream().map(this::toResponse).toList(); }
    @Operation(summary = "Xem danh mục tour")
    @GetMapping("/tours/categories") public List<TravelCategoryResponse> tours() { return categories.tours().stream().map(this::toResponse).toList(); }
    private TravelCategoryResponse toResponse(CategoryResult c) { return new TravelCategoryResponse(c.id(), c.slug(), c.name()); }
}

