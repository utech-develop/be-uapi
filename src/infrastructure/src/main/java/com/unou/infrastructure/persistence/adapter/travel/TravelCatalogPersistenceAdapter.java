package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.port.out.TravelCatalogPort;
import com.unou.domain.model.travel.Destination;
import com.unou.infrastructure.persistence.entity.travel.DestinationJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.PublishStatus;
import com.unou.infrastructure.persistence.repository.travel.DestinationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TravelCatalogPersistenceAdapter implements TravelCatalogPort {
    private final DestinationJpaRepository destinations;

    @Override public List<Destination> findPublishedDestinations() {
        return destinations.findByStatusOrderBySortOrderAscNameAsc(PublishStatus.PUBLISHED)
                .stream().map(this::toDomain).toList();
    }

    @Override public Optional<Destination> findPublishedDestinationBySlug(String slug) {
        return destinations.findBySlugAndStatus(slug, PublishStatus.PUBLISHED).map(this::toDomain);
    }

    private Destination toDomain(DestinationJpaEntity entity) {
        return new Destination(entity.getId(), entity.getSlug(), entity.getName(), entity.getRegion().name(),
                entity.getProvince(), entity.getIntro(), entity.getCoverUrl(), entity.getSortOrder(),
                entity.getStatus().name(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
