package com.unou.application.usecase.travel;

import com.unou.application.port.in.ListTravelCategoriesUseCase;
import com.unou.application.port.out.TravelCategoryPort;
import com.unou.domain.model.travel.TravelCategory;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class ListTravelCategoriesService implements ListTravelCategoriesUseCase {
    private final TravelCategoryPort categories;
    @Override public List<TravelCategory> guides() { return categories.guideCategories(); }
    @Override public List<TravelCategory> tours() { return categories.tourCategories(); }
}
