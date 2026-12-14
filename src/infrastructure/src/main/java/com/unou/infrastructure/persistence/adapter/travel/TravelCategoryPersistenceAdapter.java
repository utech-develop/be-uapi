package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.port.out.TravelCategoryPort;
import com.unou.domain.model.travel.TravelCategory;
import com.unou.infrastructure.persistence.repository.travel.PostCategoryJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.TourCategoryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TravelCategoryPersistenceAdapter implements TravelCategoryPort {
    private final PostCategoryJpaRepository postCategories;
    private final TourCategoryJpaRepository tourCategories;
    @Override public List<TravelCategory> guideCategories() {
        return postCategories.findAllByOrderBySortOrderAscNameAsc().stream().map(c -> new TravelCategory(c.getId(), c.getSlug(), c.getName())).toList();
    }
    @Override public List<TravelCategory> tourCategories() {
        return tourCategories.findAllByOrderByNameAsc().stream().map(c -> new TravelCategory(c.getId(), c.getSlug(), c.getName())).toList();
    }
}
