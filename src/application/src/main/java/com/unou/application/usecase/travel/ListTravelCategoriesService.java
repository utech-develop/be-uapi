package com.unou.application.usecase.travel;

import com.unou.application.port.in.ListTravelCategoriesUseCase;
import com.unou.application.port.out.TravelCategoryPort;
import com.unou.domain.model.travel.TravelCategory;
import com.unou.application.dto.result.TravelResults.CategoryResult;
import com.unou.application.mapper.TravelResultMapper;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class ListTravelCategoriesService implements ListTravelCategoriesUseCase {
    private final TravelCategoryPort categories;
    @Override public List<CategoryResult> guides() { return categories.guideCategories().stream().map(TravelResultMapper::toResult).toList(); }
    @Override public List<CategoryResult> tours() { return categories.tourCategories().stream().map(TravelResultMapper::toResult).toList(); }
}
